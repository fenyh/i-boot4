package com.i.boot.admin.starter.service;

import com.i.boot.system.base.service.job.BaseJobService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component("databaseHealthJob")
public class DatabaseHealthJob implements BaseJobService {
    private final JdbcTemplate jdbc;

    public DatabaseHealthJob(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void exec(String parameter) {
        jdbc.queryForObject("SELECT 1", Integer.class);
    }
}
