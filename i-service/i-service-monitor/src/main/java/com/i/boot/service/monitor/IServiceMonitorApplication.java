package com.i.boot.service.monitor;

import de.codecentric.boot.admin.server.config.EnableAdminServer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@EnableAdminServer
@SpringBootApplication
public class IServiceMonitorApplication {

    public static void main(String[] args) {
        SpringApplication.run(IServiceMonitorApplication.class, args);
    }

}
