package com.regulatrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RegulaTrackApplication {

    public static void main(String[] args) {
        SpringApplication.run(RegulaTrackApplication.class, args);
    }
}
