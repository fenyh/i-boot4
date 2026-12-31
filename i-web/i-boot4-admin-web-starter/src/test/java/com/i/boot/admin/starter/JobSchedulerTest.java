package com.i.boot.admin.starter;

import com.i.boot.admin.starter.service.JobScheduler;
import com.i.boot.system.base.service.job.BaseJobService;
import com.i.boot.utils.exception.BusinessBaseException;
import org.flywaydb.core.Flyway;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.*;

class JobSchedulerTest {
    private JdbcDataSource database(String name) {
        JdbcDataSource source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:" + name + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        new ResourceDatabasePopulator(new ClassPathResource("admin-regression.sql")).execute(source);
        return source;
    }

    private void migrate(JdbcDataSource source) {
        Flyway.configure().dataSource(source).baselineOnMigrate(true).baselineVersion("20260328").load().migrate();
    }

    @Test
    void migrationGrantsConfigurationOnlyToAdminByMark() {
        var source = database("job_roles");
        var jdbc = new JdbcTemplate(source);
        jdbc.update("UPDATE sys_role SET mark='ordinary' WHERE id=1");
        jdbc.update("UPDATE sys_role SET mark='admin' WHERE id=3");
        migrate(source);
        assertEquals(3L, jdbc.queryForObject("""
                SELECT role_id FROM sys_role_menu rm JOIN sys_menu m ON rm.menu_id=m.id
                WHERE m.permission_mark='sys:job:configure'
                """, Long.class));
    }

    @Test
    void shutdownWaitsForRunningJobAndRejectsNewWork() throws Exception {
        var source = database("job_close");
        migrate(source);
        var jdbc = new JdbcTemplate(source);
        var entered = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        BaseJobService task = parameter -> {
            entered.countDown();
            try {
                if (!release.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("等待超时");
            } catch (InterruptedException e) {
                throw new IllegalStateException("任务被提前中断", e);
            }
        };
        var scheduler = new JobScheduler(jdbc, new TransactionTemplate(new DataSourceTransactionManager(source)),
                Map.of("daily", task));
        scheduler.restore();
        scheduler.start("daily");
        var close = new FutureTask<Void>(scheduler::close, null);
        try {
            assertTrue(entered.await(3, TimeUnit.SECONDS));
            Thread.startVirtualThread(close);
            assertThrows(TimeoutException.class, () -> close.get(200, TimeUnit.MILLISECONDS));
        } finally {
            release.countDown();
        }
        close.get(3, TimeUnit.SECONDS);
        assertThrows(BusinessBaseException.class, () -> scheduler.start("daily"));
        assertEquals("SUCCESS", jdbc.queryForObject("SELECT job_status FROM sys_job_record", String.class));
        assertEquals("SUCCESS", jdbc.queryForObject("SELECT job_status FROM sys_job", String.class));
    }

    @Test
    void preventsOverlapAndRecordsFailuresAndInterruptedRuns() throws Exception {
        var source = database("jobs");
        migrate(source);
        var jdbc = new JdbcTemplate(source);
        var entered = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        BaseJobService task = parameter -> {
            if ("report".equals(parameter)) entered.countDown();
            try {
                release.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            throw new IllegalArgumentException("private details");
        };
        var scheduler = new JobScheduler(jdbc, new TransactionTemplate(new DataSourceTransactionManager(source)),
                Map.of("daily", task));
        try {
            scheduler.restore();
            assertThrows(BusinessBaseException.class, () -> scheduler.start("unknown"));
            assertThrows(BusinessBaseException.class, () -> scheduler.preview("0 0 0 31 2 *"));
            scheduler.configure("daily", "0 0 1 * * *", "日报", "report");
            scheduler.start("daily");
            assertTrue(entered.await(3, TimeUnit.SECONDS));
            assertThrows(BusinessBaseException.class, () -> scheduler.start("daily"));
            release.countDown();
            for (int i = 0; i < 100 && "RUNNING".equals(jdbc.queryForObject("SELECT job_status FROM sys_job", String.class)); i++) {
                Thread.sleep(20);
            }
            assertEquals("FAIL", jdbc.queryForObject("SELECT job_status FROM sys_job_record", String.class));
            assertFalse(jdbc.queryForObject("SELECT job_message FROM sys_job", String.class).contains("private details"));
            jdbc.update("UPDATE sys_job SET job_status='RUNNING', dic_status='1'");
            jdbc.update("UPDATE sys_job_record SET job_status='RUNNING'");
            scheduler.restore();
            assertEquals("进程中断", jdbc.queryForObject("SELECT job_message FROM sys_job_record", String.class));
            assertEquals("1", jdbc.queryForObject("SELECT dic_status FROM sys_job", String.class));
        } finally {
            release.countDown();
            scheduler.close();
        }
    }
}
