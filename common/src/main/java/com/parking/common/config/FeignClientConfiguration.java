package com.parking.common.config;

import feign.Logger;
import org.springframework.context.annotation.Bean;

// 自定义输出日志文件
public class FeignClientConfiguration {
    @Bean
    public Logger.Level feignLoggerLevel(){
        return Logger.Level.FULL;
    }
}
