package com.parking.common.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = "com.parking.common")
@MapperScan(basePackages = "com.parking.common.dao")
@ComponentScan(basePackages = "com.parking.common.clients")
public class CommonAutoConfiguration {
}
