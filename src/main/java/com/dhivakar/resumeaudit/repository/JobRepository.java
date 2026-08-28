package com.dhivakar.resumeaudit.repository;

import com.dhivakar.resumeaudit.entity.Job;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends MongoRepository<Job, String> {
    List<Job> findByStatus(String status);
    List<Job> findByHrUserId(String hrUserId);
}
