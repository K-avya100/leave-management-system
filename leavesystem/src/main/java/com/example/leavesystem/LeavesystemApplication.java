package com.example.leavesystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LeavesystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(LeavesystemApplication.class, args);
    }
}