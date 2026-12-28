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
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ScheduledFuture;

@Slf4j
@Service
public class JobScheduler {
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
            refresh(name);
        }
    }

    public synchronized void configure(String name, String cron, String description) {
        requireHandler(name);
        if (!CronExpression.isValidExpression(cron)) {
            throw new BusinessBaseException("Cron 表达式无效，示例：0 */5 * * * *");
        }
        jdbc.update("UPDATE sys_job SET job_cron=?, job_desc=?, update_time=now() WHERE job_name=?", cron, description, name);
        refresh(name);
    }

    public synchronized void switchJob(String name, String status) {
        requireHandler(name);
        jdbc.update("UPDATE sys_job SET dic_status=?, update_time=now() WHERE job_name=?", status, name);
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

    public void start(String name) {
        requireHandler(name);
        long id = begin(name, "手动");
        if (id == 0) {
            throw new BusinessBaseException("任务正在运行");
        }
        timer.execute(() -> execute(name, id));
    }

    private void requireHandler(String name) {
        if (!handlers.containsKey(name)) {
            throw new BusinessBaseException("任务未注册");
        }
    }

    private void run(String name, String trigger) {
        long id = begin(name, trigger);
        if (id != 0) {
            execute(name, id);
        }
    }

    private long begin(String name, String trigger) {
        return transactions.execute(status -> claim(name, trigger));
    }

    private long claim(String name, String trigger) {
        int changed = jdbc.update("""
                UPDATE sys_job SET job_status='RUNNING', job_star_time=now(), job_end_time=NULL,
                    job_time_consuming=NULL, job_message=NULL, update_time=now()
                WHERE job_name=? AND (job_status IS NULL OR job_status<>'RUNNING')
                """, name);
        if (changed == 0) {
            return 0;
        }
        long id = IdUtil.getSnowflakeNextId();
        jdbc.update("""
                INSERT INTO sys_job_record(id,job_name,job_desc,job_cron,job_status,job_star_time,remark,create_time,update_time)
                SELECT ?,job_name,job_desc,job_cron,job_status,job_star_time,?,now(),now() FROM sys_job WHERE job_name=?
                """, id, trigger, name);
        return id;
    }

    private void execute(String name, long id) {
        long start = System.nanoTime();
        try {
            handlers.get(name).exec();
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
        timer.shutdown();
    }
}
