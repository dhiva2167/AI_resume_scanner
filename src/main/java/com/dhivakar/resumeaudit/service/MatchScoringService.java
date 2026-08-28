package com.dhivakar.resumeaudit.service;

import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MatchScoringService {

    private static final Set<String> STOP_WORDS = Set.of(
            "about", "after", "and", "are", "for", "from", "have", "into", "our",
            "that", "the", "their", "this", "with", "you", "your", "will", "years");

    public int score(String resumeText, String jobDescription) {
        return score(resumeText, "", jobDescription);
    }

    public int score(String resumeText, String githubEvidence, String jobDescription) {
        Set<String> resumeTerms = terms(resumeText);
        Set<String> githubTerms = terms(githubEvidence);
        Set<String> jobTerms = terms(jobDescription);
        if (jobTerms.isEmpty()) return 0;
        long resumeMatches = jobTerms.stream().filter(resumeTerms::contains).count();
        long githubMatches = jobTerms.stream().filter(githubTerms::contains).count();
        double weightedMatches = resumeMatches * 0.7 + githubMatches * 0.3;
        return (int) Math.round((weightedMatches * 100.0) / jobTerms.size());
    }

    private Set<String> terms(String text) {
        return Arrays.stream(text.toLowerCase().split("[^a-z0-9+#.]+"))
                .filter(term -> term.length() > 2 && !STOP_WORDS.contains(term))
                .collect(Collectors.toSet());
    }
}