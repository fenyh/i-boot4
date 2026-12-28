package com.i.boot.web.core.configuration;

import com.alibaba.ttl.threadpool.TtlExecutors;
import org.jspecify.annotations.NonNull;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.VirtualThreadTaskExecutor;

import java.util.Map;
import java.util.concurrent.Executor;

/**
 * @author : hui
 * @date : Created in 2024/6/24 11:24
 * @description :
 */
@Configuration
public class ExecutorConfiguration {

    @Bean("virtualThreadTaskExecutor")
    public Executor createExecutors() {
        return TtlExecutors.getTtlExecutor(new VirtualThreadTaskExecutor("vt-") {
            @Override
            public void execute(@NonNull Runnable task) {
                Map<String, String> context = MDC.getCopyOfContextMap();
                super.execute(() -> {
                    boolean isNewContext = false;
                    try {
                        if (context != null) {
                            MDC.setContextMap(context);
                            isNewContext = true;
                        }
                        task.run();
                    } finally {
                        if (isNewContext) {
                            MDC.clear();
                        }
                    }
                });
            }
        });
    }
}
