package com.dhivakar.resumeaudit.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Slim projection for the history sidebar - avoids sending the full report + text for every row. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditHistoryItem {
    private String id;
    private String fileName;
    private LocalDateTime uploadedAt;
    private int fairnessScore;
    private String riskLevel;
    private int flagCount;
    private int matchPercentage;
    private String jobId;
    private String candidateId;
}
