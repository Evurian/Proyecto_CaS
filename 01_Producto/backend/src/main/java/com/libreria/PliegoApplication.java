package com.libreria;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class PliegoApplication {
    public static void main(String[] args) {
        SpringApplication.run(PliegoApplication.class, args);
    }

    @Bean
    Clock relojLocal() {
        return Clock.system(ZoneId.of("America/Lima"));
    }
}
