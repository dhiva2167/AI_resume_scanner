package com.dhivakar.resumeaudit.entity;

import com.dhivakar.resumeaudit.dto.BiasReport;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * One document per resume audited, in the "audit_records" collection.
 *
 * fairnessScore/riskLevel/flagCount are duplicated at the top level even
 * though they also live inside biasReport - that's deliberate denormalization
 * so the history list can be queried with a lightweight field projection
 * (see AuditRecordRepository.findSummaries) instead of pulling the full
 * report and both text blobs for every row just to render a sidebar.
 */
@Document(collection = "audit_records")
@Getter
@Setter
public class AuditRecord {

    @Id
    private String id;

    private String fileName;
    private LocalDateTime uploadedAt;

    private int fairnessScore;
    private String riskLevel;
    private int flagCount;
    
    // New fields for ATS workflow
    private String jobId;
    private String candidateId;
    private int matchPercentage;

    private BiasReport biasReport;
    private String originalText;
    private String redactedText;
}
