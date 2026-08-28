package com.dhivakar.resumeaudit.controller;

import com.dhivakar.resumeaudit.dto.AuditHistoryItem;
import com.dhivakar.resumeaudit.dto.AuditResponse;
import com.dhivakar.resumeaudit.dto.BiasReport;
import com.dhivakar.resumeaudit.service.AIAuditService;
import com.dhivakar.resumeaudit.service.AuditPersistenceService;
import com.dhivakar.resumeaudit.service.GitHubEvidenceService;
import com.dhivakar.resumeaudit.service.MatchScoringService;
import com.dhivakar.resumeaudit.service.RedactionService;
import com.dhivakar.resumeaudit.service.ResumeParserService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class AuditController {

    private final ResumeParserService parserService;
    private final AIAuditService aiAuditService;
    private final RedactionService redactionService;
    private final AuditPersistenceService persistenceService;
    private final MatchScoringService matchScoringService;
    private final GitHubEvidenceService gitHubEvidenceService;

    public AuditController(ResumeParserService parserService,
                            AIAuditService aiAuditService,
                            RedactionService redactionService,
                            AuditPersistenceService persistenceService,
                            MatchScoringService matchScoringService,
                            GitHubEvidenceService gitHubEvidenceService) {
        this.parserService = parserService;
        this.aiAuditService = aiAuditService;
        this.redactionService = redactionService;
        this.persistenceService = persistenceService;
        this.matchScoringService = matchScoringService;
        this.gitHubEvidenceService = gitHubEvidenceService;
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }

    /** Runs a full audit on an uploaded resume and persists it to history. */
    @PostMapping(value = "/audits", consumes = "multipart/form-data")
    public ResponseEntity<AuditResponse> runAudit(@RequestParam("resume") MultipartFile resume,
                                                   @RequestParam(value = "jobDescription", required = false) String jobDescription,
                                                   @RequestParam(value = "jobId", required = false) String jobId,
                                                   @RequestParam(value = "candidateId", required = false) String candidateId,
                                                   @RequestParam(value = "githubUrl", required = false) String githubUrl) {
        String resumeText = parserService.extractText(resume);
        BiasReport report = aiAuditService.audit(resumeText);
        String redactedText = redactionService.redact(resumeText, report);
        String githubEvidence = gitHubEvidenceService.fetchReadmes(githubUrl);
        int matchPercentage = jobDescription == null || jobDescription.isBlank()
            ? 0 : matchScoringService.score(resumeText, githubEvidence, jobDescription);

        AuditResponse response = persistenceService.save(
            resume.getOriginalFilename(), resumeText, redactedText, report,
            matchPercentage, jobId, candidateId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/audits")
    public ResponseEntity<List<AuditHistoryItem>> listHistory() {
        return ResponseEntity.ok(persistenceService.listHistory());
    }

    @GetMapping("/audits/candidate/{candidateId}")
    public ResponseEntity<List<AuditHistoryItem>> listCandidateAudits(@PathVariable String candidateId) {
        return ResponseEntity.ok(persistenceService.listByCandidate(candidateId));
    }

    @GetMapping("/audits/job/{jobId}")
    public ResponseEntity<List<AuditHistoryItem>> listJobAudits(@PathVariable String jobId) {
        return ResponseEntity.ok(persistenceService.listByJob(jobId));
    }

    @GetMapping("/audits/{id}")
    public ResponseEntity<AuditResponse> getAudit(@PathVariable String id) {
        return ResponseEntity.ok(persistenceService.getById(id));
    }

    /** Downloads the redacted/anonymized resume as a plain text file. */
    @GetMapping("/audits/{id}/redacted")
    public ResponseEntity<byte[]> downloadRedacted(@PathVariable String id) {
        String redactedText = persistenceService.getRedactedText(id);
        byte[] bytes = redactedText.getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"redacted-resume-" + id + ".txt\"")
                .contentType(MediaType.TEXT_PLAIN)
                .body(bytes);
    }

    @GetMapping("/audits/{id}/report")
    public ResponseEntity<byte[]> downloadReport(@PathVariable String id) {
        AuditResponse audit = persistenceService.getById(id);
        BiasReport report = audit.getBiasReport();
        StringBuilder content = new StringBuilder()
                .append("SCREEN BIAS AUDIT REPORT\n")
                .append("Resume: ").append(audit.getFileName()).append('\n')
                .append("Fairness score: ").append(report.getFairnessScore()).append("/100\n")
                .append("Risk level: ").append(report.getRiskLevel()).append("\n\n")
                .append("Summary\n").append(report.getSummary() == null ? "" : report.getSummary()).append("\n\n")
                .append("FLAGGED CONTENT\n");
        if (report.getFlags() == null || report.getFlags().isEmpty()) {
            content.append("No bias-risk language detected.\n");
        } else {
            report.getFlags().forEach(flag -> content.append("\n[")
                    .append(flag.getCategory()).append(" / ").append(flag.getSeverity()).append("]\n")
                    .append("Flagged text: ").append(flag.getFlaggedText()).append('\n')
                    .append("Explanation: ").append(flag.getExplanation()).append('\n')
                    .append("Suggestion: ").append(flag.getSuggestion()).append('\n'));
        }
        return download(content.toString(), "bias-audit-" + id + ".txt", MediaType.TEXT_PLAIN);
    }

    @GetMapping("/audits/comparison")
    public ResponseEntity<byte[]> downloadComparison(@RequestParam("ids") List<String> ids,
                                                      @RequestParam(value = "anonymized", defaultValue = "false") boolean anonymized) {
        String csv = "Candidate,Match percentage,Fairness score,Risk level,Flag count,Flagged text,Category,Severity,Explanation,Suggestion\n"
                + java.util.stream.IntStream.range(0, ids.size())
                .mapToObj(index -> new Object[] { anonymized ? "Candidate " + String.format("%02d", index + 1) : null,
                        persistenceService.getById(ids.get(index)) })
                .flatMap(audit -> {
                    String candidateName = audit[0] == null ? ((AuditResponse) audit[1]).getFileName() : (String) audit[0];
                    AuditResponse auditResponse = (AuditResponse) audit[1];
                    BiasReport report = auditResponse.getBiasReport();
                    if (report.getFlags() == null || report.getFlags().isEmpty()) {
                        return java.util.stream.Stream.of(csvRow(candidateName, auditResponse.getMatchPercentage(), report, null));
                    }
                    return report.getFlags().stream().map(flag -> csvRow(candidateName, auditResponse.getMatchPercentage(), report, flag));
                }).collect(Collectors.joining("\n"));
        return download(csv, "candidate-comparison.csv", MediaType.parseMediaType("text/csv"));
    }

    private String csvRow(String fileName, int matchPercentage, BiasReport report, com.dhivakar.resumeaudit.dto.BiasFlag flag) {
        return List.of(fileName, String.valueOf(matchPercentage), String.valueOf(report.getFairnessScore()),
                report.getRiskLevel(), String.valueOf(report.getFlags() == null ? 0 : report.getFlags().size()),
                flag == null ? "" : flag.getFlaggedText(), flag == null ? "" : flag.getCategory(),
                flag == null ? "" : flag.getSeverity(), flag == null ? "" : flag.getExplanation(),
                flag == null ? "" : flag.getSuggestion()).stream().map(this::csvEscape).collect(Collectors.joining(","));
    }

    private String csvEscape(String value) {
        return "\"" + (value == null ? "" : value.replace("\"", "\"\"")) + "\"";
    }

    private ResponseEntity<byte[]> download(String content, String filename, MediaType mediaType) {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(mediaType).body(content.getBytes(StandardCharsets.UTF_8));
    }

    @DeleteMapping("/audits/{id}")
    public ResponseEntity<Void> deleteAudit(@PathVariable String id) {
        persistenceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
