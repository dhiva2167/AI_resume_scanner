package com.dhivakar.resumeaudit.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditResponse {
    private String id;
    private String fileName;
    private LocalDateTime uploadedAt;
    private BiasReport biasReport;
    private String redactedText;
    private int matchPercentage;
    private String jobId;
    private String candidateId;
}
