package com.tripnest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TripnestBusBookingApplication {

    public static void main(String[] args) {

        SpringApplication.run(
                TripnestBusBookingApplication.class,
                args
        );
    }
}