package com.acme.acceptance.business.product;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "IBOOT_VERIFY_LOCAL", matches = "true")
class JobFlowTest extends ProductFlowTest {
    @Override
    void loginMenuCrudAndPermissions() {}

    @Test
    void manageAndRun() throws Exception {
        login("iboot", System.getenv("IBOOT_ADMIN_PASSWORD"));
        String path = "/sys/admin/job/";
        String name = "databaseHealthJob";
        String menus = get("/sys/admin/menu/list/user").toString();
        assertTrue(menus.contains("sys:job:configure"));
        assertFalse(menus.contains("sys:rate:limit:page"));
        assertFalse(menus.contains("sys:sentinel:page"));
        boolean redis = "redis".equals(System.getenv("IBOOT_CACHE"));
        assertEquals(redis, menus.contains("sys:online:user:page"));
        if (redis) assertTrue(post("/sys/admin/online/page", Map.of()).path("size").asInt() > 0);
        assertFalse(menus.contains("sys:job:xxl"));
        var job = get(path + "page?jobName=" + name).path("list").get(0);
        assertEquals("0", job.path("dicStatus").asString());
        var settings = Map.of("jobName", name, "jobCron", "* * * * * *", "jobParam", "probe");
        assertEquals(3, post(path + "preview", settings).size());
        assertNotEquals(200, request(path + "configure", Map.of("jobName", name, "jobCron", "bad")).path("code").asInt());
        post(path + "configure", settings);
        assertEquals("probe", get(path + "page?jobName=" + name).path("list").get(0).path("jobParam").asString());
        jdbc.update("DELETE FROM sys_job_record WHERE job_name=?", name);
        post(path + "start", Map.of("jobName", name));
        awaitSuccess("手动");
        try {
            post(path + "change/status", Map.of("jobName", name, "dicStatus", "1"));
            awaitSuccess("自动");
        } finally {
            post(path + "change/status", Map.of("jobName", name, "dicStatus", "0"));
        }
        int count = get(path + "record/page?jobStatus=SUCCESS").path("size").asInt();
        assertTrue(count >= 2);
        Thread.sleep(1200);
        assertEquals(count, get(path + "record/page?jobStatus=SUCCESS").path("size").asInt());
    }

    private void awaitSuccess(String trigger) throws InterruptedException {
        for (int i = 0; i < 50; i++) {
            if (jdbc.queryForObject("SELECT count(*) FROM sys_job_record WHERE job_name='databaseHealthJob' AND remark=? AND job_status='SUCCESS'",
                    Integer.class, trigger) > 0) return;
            Thread.sleep(100);
        }
        fail(trigger + "执行超时");
    }
}
