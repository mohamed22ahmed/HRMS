package com.hrms.scheduling;

import org.springframework.boot.SpringApplication;

// Starts the service on your own computer, with the settings from application-local.yaml.
// When it runs, it prints two tokens for Postman.
public class LocalApplication {
    public static void main(String[] args) {
        SpringApplication.from(SchedulingServiceApplication::main).withAdditionalProfiles("local").run(args);
        StubToken.print();
    }
}
