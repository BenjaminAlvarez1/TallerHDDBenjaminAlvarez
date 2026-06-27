package com.sansaweigh;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@SpringBootApplication
@EnableMongoAuditing
public class SansaWeighApplication {
    public static void main(String[] args) {
        SpringApplication.run(SansaWeighApplication.class, args);
    }
}
