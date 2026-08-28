package com.dhivakar.resumeaudit.entity;

import com.dhivakar.resumeaudit.dto.BiasReport;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "jobs")
@Getter
@Setter
public class Job {

    @Id
    private String id;

    private String title;
    private String description;
    
    // The ID of the HR user who posted this job
    private String hrUserId; 
    
    // e.g., "OPEN", "CLOSED"
    private String status; 

    private LocalDateTime createdAt;
    private BiasReport biasReport;
}
