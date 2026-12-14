package com.mohamed.moviemining;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class MovieMiningApplication {

    public static void main(String[] args) {
        SpringApplication.run(MovieMiningApplication.class, args);
    }
}
