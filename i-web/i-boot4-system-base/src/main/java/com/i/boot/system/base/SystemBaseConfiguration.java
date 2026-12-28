package com.i.boot.system.base;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 系统基础业务域装配：扫描 Sys* 的 Mapper 与 Service
 *
 * @author : hui
 * date : 2026/8/23
 */
@Configuration
@MapperScan(value = "com.i.boot.system.base.mapper")
@ComponentScan(value = "com.i.boot.system.base")
public class SystemBaseConfiguration {
}
