package com.ium.api;

import com.ium.api.config.EnvFileLoader;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@ConfigurationPropertiesScan
@SpringBootApplication
public class IumApiApplication {
    public static void main(String[] args) {
        EnvFileLoader.load();
        SpringApplication.run(IumApiApplication.class, args);
    }
}
