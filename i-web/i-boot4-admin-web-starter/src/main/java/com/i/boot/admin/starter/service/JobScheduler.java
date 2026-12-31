package com.i.boot.admin.starter.service;

import cn.hutool.core.util.IdUtil;
import com.i.boot.system.base.service.job.BaseJobService;
import com.i.boot.utils.exception.BusinessBaseException;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Service;

import org.springframework.transaction.support.TransactionTemplate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ScheduledFuture;

@Slf4j
@Service
public class JobScheduler {
    private boolean closing;
    private final JdbcTemplate jdbc;
    private final TransactionTemplate transactions;
    private final Map<String, BaseJobService> handlers;
    private final ThreadPoolTaskScheduler timer = new ThreadPoolTaskScheduler();
    private final Map<String, ScheduledFuture<?>> schedules = new HashMap<>();

    public JobScheduler(JdbcTemplate jdbc, TransactionTemplate transactions, Map<String, BaseJobService> handlers) {
        this.jdbc = jdbc;
        this.transactions = transactions;
        this.handlers = handlers;
        timer.setPoolSize(4);
        timer.setRemoveOnCancelPolicy(true);
        timer.setThreadNamePrefix("iboot-job-");
        timer.setWaitForTasksToCompleteOnShutdown(true);
        timer.setAwaitTerminationSeconds(30);
        timer.initialize();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void restore() {
        jdbc.update("UPDATE sys_job_record SET job_status='FAIL', job_message='进程中断', job_end_time=now(), update_time=now() WHERE job_status='RUNNING'");
        jdbc.update("UPDATE sys_job SET job_status='FAIL', job_message='进程中断', job_end_time=now(), update_time=now() WHERE job_status='RUNNING'");
        for (String name : handlers.keySet()) {
            jdbc.update("""
                    INSERT INTO sys_job(id,job_name,job_desc,dic_status,job_cron,job_status,create_time,update_time)
                    SELECT ?,?,?,'0','0 */5 * * * *',NULL,now(),now()
                    WHERE NOT EXISTS (SELECT 1 FROM sys_job WHERE job_name=?)
                    """, IdUtil.getSnowflakeNextId(), name, name.equals("databaseHealthJob") ? "数据库连通性检查" : name, name);
            try {
                refresh(name);
            } catch (IllegalArgumentException ex) {
                log.warn("任务 {} 原有 Cron 无效，已停用", name);
                jdbc.update("UPDATE sys_job SET dic_status='0' WHERE job_name=?", name);
            }
        }
    }

    public List<String> preview(String cron) {
        if (!CronExpression.isValidExpression(cron)) {
            throw new BusinessBaseException("Cron 表达式无效，示例：0 */5 * * * *");
        }
        var expression = CronExpression.parse(cron);
        var next = ZonedDateTime.now();
        List<String> times = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            next = expression.next(next);
            if (next == null) {
                throw new BusinessBaseException("该表达式没有可执行的日期");
            }
            times.add(next.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss XXX")));
        }
        return times;
    }

    public synchronized void configure(String name, String cron, String description, String parameter) {
        requireHandler(name);
        preview(cron);
        jdbc.update("UPDATE sys_job SET job_cron=?, job_desc=?, job_param=?, update_time=now() WHERE job_name=?",
                cron, description, parameter, name);
        refresh(name);
    }

    public synchronized void switchJob(String name, String status) {
        if ("1".equals(status)) {
            requireHandler(name);
            preview(jdbc.queryForObject("SELECT job_cron FROM sys_job WHERE job_name=?", String.class, name));
        }
        if (jdbc.update("UPDATE sys_job SET dic_status=?, update_time=now() WHERE job_name=?", status, name) == 0) {
            throw new BusinessBaseException("任务不存在");
        }
        refresh(name);
    }

    private void refresh(String name) {
        var old = schedules.remove(name);
        if (old != null) {
            old.cancel(false);
        }
        var active = jdbc.queryForList("SELECT job_cron FROM sys_job WHERE job_name=? AND dic_status='1'", String.class, name);
        if (!active.isEmpty()) {
            schedules.put(name, timer.schedule(() -> run(name, "自动"), new CronTrigger(active.getFirst())));
        }
    }

    public synchronized void start(String name) {
        requireHandler(name);
        Run run = begin(name, "手动");
        if (run == null) {
            throw new BusinessBaseException("任务正在运行");
        }
        timer.execute(() -> execute(name, run));
    }

    private void requireHandler(String name) {
        if (closing) {
            throw new BusinessBaseException("调度器正在关闭");
        }
        if (!handlers.containsKey(name)) {
            throw new BusinessBaseException("任务未注册");
        }
    }

    private void run(String name, String trigger) {
        Run run = begin(name, trigger);
        if (run != null) {
            execute(name, run);
        }
    }

    private record Run(long id, String parameter) {}

    private Run begin(String name, String trigger) {
        return transactions.execute(status -> claim(name, trigger));
    }

    private Run claim(String name, String trigger) {
        int changed = jdbc.update("""
                UPDATE sys_job SET job_status='RUNNING', job_star_time=now(), job_end_time=NULL,
                    job_time_consuming=NULL, job_message=NULL, update_time=now()
                WHERE job_name=? AND (job_status IS NULL OR job_status<>'RUNNING')
                  AND (dic_status='1' OR ?='手动')
                """, name, trigger);
        if (changed == 0) {
            return null;
        }
        long id = IdUtil.getSnowflakeNextId();
        jdbc.update("""
                INSERT INTO sys_job_record(id,job_name,job_desc,job_cron,job_status,job_star_time,remark,create_time,update_time)
                SELECT ?,job_name,job_desc,job_cron,job_status,job_star_time,?,now(),now() FROM sys_job WHERE job_name=?
                """, id, trigger, name);
        return new Run(id, jdbc.queryForObject("SELECT job_param FROM sys_job WHERE job_name=?", String.class, name));
    }

    private void execute(String name, Run run) {
        long id = run.id();
        long start = System.nanoTime();
        try {
            handlers.get(name).exec(run.parameter());
        } catch (Exception e) {
            log.error("任务 {} 执行失败，记录 {}", name, id, e);
            finish(name, id, start, "FAIL", e.getClass().getSimpleName() + "，详情见服务日志");
            return;
        }
        finish(name, id, start, "SUCCESS", null);
    }

    private void finish(String name, long id, long start, String result, String message) {
        long elapsed = (System.nanoTime() - start) / 1_000_000;
        transactions.executeWithoutResult(status -> {
            jdbc.update("""
                    UPDATE sys_job_record SET job_status=?, job_message=?, job_time_consuming=?, job_end_time=now(),
                        update_time=now() WHERE id=?
                    """, result, message, elapsed, id);
            jdbc.update("""
                    UPDATE sys_job SET job_status=?, job_message=?, job_time_consuming=?, job_end_time=now(),
                        update_time=now() WHERE job_name=?
                    """, result, message, elapsed, name);
        });
    }

    @PreDestroy
    public void close() {
        synchronized (this) {
            closing = true;
            schedules.values().forEach(schedule -> schedule.cancel(false));
            schedules.clear();
        }
        var executor = timer.getScheduledThreadPoolExecutor();
        timer.shutdown();
        if (!executor.isTerminated()) {
            executor.shutdownNow();
        }
    }
}
