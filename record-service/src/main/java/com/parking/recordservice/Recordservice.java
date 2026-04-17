
package com.parking.recordservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
//@ComponentScan(basePackages = {"com.parking.recordservice", "com.parking.common"})
public class Recordservice {
    public static void main(String[] args) {
        SpringApplication.run(Recordservice.class, args);
    }
}
