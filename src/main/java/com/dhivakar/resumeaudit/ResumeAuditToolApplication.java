package com.dhivakar.resumeaudit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;

@SpringBootApplication
public class ResumeAuditToolApplication {

    public static void main(String[] args) {
        SpringApplication.run(ResumeAuditToolApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void printUrl(ApplicationReadyEvent event) {
        Environment env = event.getApplicationContext().getEnvironment();
        String port = env.getProperty("server.port", "8080");
        System.out.println("\n>>> App is ready: http://localhost:" + port + "\n");
    }
}