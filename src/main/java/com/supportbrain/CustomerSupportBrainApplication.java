package com.supportbrain;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.supportbrain")
public class CustomerSupportBrainApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerSupportBrainApplication.class, args);
    }
}
