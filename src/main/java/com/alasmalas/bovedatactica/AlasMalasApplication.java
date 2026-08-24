package com.alasmalas.bovedatactica;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AlasMalasApplication {

    public static void main(String[] args) {
        SpringApplication.run(AlasMalasApplication.class, args);
    }
}
