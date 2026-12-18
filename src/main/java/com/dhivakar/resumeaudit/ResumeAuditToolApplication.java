package com.dhivakar.resumeaudit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class ResumeAuditToolApplication {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(ResumeAuditToolApplication.class);
        Map<String, Object> defaults = new HashMap<>();
        defaults.put("spring.application.name", "resume-audit-tool");
        String port = System.getenv("PORT");
        defaults.put("server.port", (port != null && !port.isBlank()) ? port : "8080");
        defaults.put("spring.servlet.multipart.max-file-size", "5MB");
        defaults.put("spring.servlet.multipart.max-request-size", "5MB");
        String mongoUri = System.getenv("MONGODB_URI");
        defaults.put("spring.data.mongodb.uri",
                (mongoUri != null && !mongoUri.isBlank()) ? mongoUri : "mongodb://localhost:27017/resumeaudit");
        app.setDefaultProperties(defaults);
        app.run(args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void printUrl(ApplicationReadyEvent event) {
        Environment env = event.getApplicationContext().getEnvironment();
        String port = env.getProperty("server.port", "8080");
        System.out.println("\n>>> App is ready: http://localhost:" + port + "\n");
    }
}