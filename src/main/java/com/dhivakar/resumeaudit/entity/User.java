package com.dhivakar.resumeaudit.entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "users")
@Getter
@Setter
public class User {

    @Id
    private String id;

    private String email;
    private String name;
    
    // "HR" or "CANDIDATE"
    private String role; 

    private LocalDateTime createdAt;
}
