package com.dhivakar.resumeaudit.repository;

import com.dhivakar.resumeaudit.entity.AuditRecord;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface AuditRecordRepository extends MongoRepository<AuditRecord, String> {

    /**
     * Fetches everything except the two text blobs and the full nested report -
     * plenty for the history sidebar, and avoids pulling potentially large
     * resume text over the wire just to show a filename and a score.
     */
    @Query(value = "{}", fields = "{ 'originalText': 0, 'redactedText': 0, 'biasReport': 0 }")
    List<AuditRecord> findSummaries(Sort sort);
    
    @Query(value = "{ 'jobId' : ?0 }", fields = "{ 'originalText': 0, 'redactedText': 0 }")
    List<AuditRecord> findSummariesByJobIdOrderByMatchPercentageDesc(String jobId);

    List<AuditRecord> findByCandidateIdOrderByUploadedAtDesc(String candidateId);
}
