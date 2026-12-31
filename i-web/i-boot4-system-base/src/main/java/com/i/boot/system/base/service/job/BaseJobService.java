package com.i.boot.system.base.service.job;

@FunctionalInterface
public interface BaseJobService {
    void exec(String parameter);
}
