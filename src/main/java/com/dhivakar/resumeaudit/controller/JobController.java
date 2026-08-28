package com.dhivakar.resumeaudit.controller;

import com.dhivakar.resumeaudit.entity.Job;
import com.dhivakar.resumeaudit.repository.JobRepository;
import com.dhivakar.resumeaudit.service.AIAuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private AIAuditService aiAuditService;

    @GetMapping
    public List<Job> getAllOpenJobs() {
        // Typically a candidate would see all OPEN jobs
        return jobRepository.findByStatus("OPEN");
    }
    
    @GetMapping("/hr/{hrUserId}")
    public List<Job> getJobsByHr(@PathVariable String hrUserId) {
        return jobRepository.findByHrUserId(hrUserId);
    }

    @PostMapping
    public ResponseEntity<Job> createJob(@RequestBody Job job) {
        job.setStatus("OPEN");
        job.setCreatedAt(LocalDateTime.now());
        job.setBiasReport(aiAuditService.auditJobDescription(job.getDescription()));
        Job saved = jobRepository.save(job);
        return ResponseEntity.ok(saved);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Job> getJobById(@PathVariable String id) {
        return jobRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
