
package com.parking.paymentservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = {"com.parking.common.clients", "com.parking.paymentservice"})
public class Paymentservice {
    public static void main(String[] args) {
        SpringApplication.run(Paymentservice.class, args);
    }
}
