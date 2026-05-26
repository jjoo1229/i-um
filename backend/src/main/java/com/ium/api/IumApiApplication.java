package com.ium.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class IumApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(IumApiApplication.class, args);
    }
}
