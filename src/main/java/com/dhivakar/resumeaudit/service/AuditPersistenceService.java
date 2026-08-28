package com.dhivakar.resumeaudit.service;

import com.dhivakar.resumeaudit.dto.AuditHistoryItem;
import com.dhivakar.resumeaudit.dto.AuditResponse;
import com.dhivakar.resumeaudit.dto.BiasReport;
import com.dhivakar.resumeaudit.entity.AuditRecord;
import com.dhivakar.resumeaudit.exception.AuditNotFoundException;
import com.dhivakar.resumeaudit.repository.AuditRecordRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Handles save/list/get/delete for audit history.
 *
 * Unlike the earlier H2/JPA version, there's no manual JSON serialization
 * here - biasReport is stored as a native embedded document, and Spring
 * Data's MappingMongoConverter handles the (de)serialization automatically.
 */
@Service
public class AuditPersistenceService {

    private final AuditRecordRepository repository;

    public AuditPersistenceService(AuditRecordRepository repository) {
        this.repository = repository;
    }

    public AuditResponse save(String fileName, String originalText, String redactedText, BiasReport report) {
        return save(fileName, originalText, redactedText, report, 0, null, null);
    }

    public AuditResponse save(String fileName, String originalText, String redactedText,
                              BiasReport report, int matchPercentage, String jobId, String candidateId) {
        AuditRecord record = new AuditRecord();
        record.setFileName(fileName);
        record.setUploadedAt(LocalDateTime.now());
        record.setFairnessScore(report.getFairnessScore());
        record.setRiskLevel(report.getRiskLevel());
        record.setFlagCount(report.getFlags() == null ? 0 : report.getFlags().size());
        record.setBiasReport(report);
        record.setOriginalText(originalText);
        record.setRedactedText(redactedText);
        record.setMatchPercentage(matchPercentage);
        record.setJobId(jobId);
        record.setCandidateId(candidateId);

        AuditRecord saved = repository.save(record);
        return toResponse(saved);
    }

    public List<AuditHistoryItem> listHistory() {
        Sort newestFirst = Sort.by(Sort.Direction.DESC, "uploadedAt");
        return repository.findSummaries(newestFirst).stream()
                .map(r -> new AuditHistoryItem(
                        r.getId(), r.getFileName(), r.getUploadedAt(),
                        r.getFairnessScore(), r.getRiskLevel(), r.getFlagCount(),
                        r.getMatchPercentage(), r.getJobId(), r.getCandidateId()))
                .toList();
    }

                public List<AuditHistoryItem> listByCandidate(String candidateId) {
                return repository.findByCandidateIdOrderByUploadedAtDesc(candidateId).stream()
                    .map(r -> new AuditHistoryItem(r.getId(), r.getFileName(), r.getUploadedAt(),
                        r.getFairnessScore(), r.getRiskLevel(), r.getFlagCount(),
                        r.getMatchPercentage(), r.getJobId(), r.getCandidateId()))
                    .toList();
                }

                public List<AuditHistoryItem> listByJob(String jobId) {
                return repository.findSummariesByJobIdOrderByMatchPercentageDesc(jobId).stream()
                            .sorted(Comparator.comparingInt(AuditRecord::getMatchPercentage).reversed())
                    .map(r -> new AuditHistoryItem(r.getId(), r.getFileName(), r.getUploadedAt(),
                        r.getFairnessScore(), r.getRiskLevel(), r.getFlagCount(),
                        r.getMatchPercentage(), r.getJobId(), r.getCandidateId()))
                    .toList();
                }

    public AuditResponse getById(String id) {
        AuditRecord record = repository.findById(id)
                .orElseThrow(() -> new AuditNotFoundException(id));
        return toResponse(record);
    }

    public String getRedactedText(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new AuditNotFoundException(id))
                .getRedactedText();
    }

    public void delete(String id) {
        if (!repository.existsById(id)) {
            throw new AuditNotFoundException(id);
        }
        repository.deleteById(id);
    }

    private AuditResponse toResponse(AuditRecord record) {
        return new AuditResponse(
                record.getId(), record.getFileName(), record.getUploadedAt(),
                record.getBiasReport(), record.getRedactedText(), record.getMatchPercentage(),
                record.getJobId(), record.getCandidateId());
    }
}
