package com.example.englishservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class EnglishServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EnglishServiceApplication.class, args);
    }

}
