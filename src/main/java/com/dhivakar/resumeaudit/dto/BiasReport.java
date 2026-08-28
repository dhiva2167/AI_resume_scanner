package com.dhivakar.resumeaudit.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BiasReport {
    private int fairnessScore;               // 0-100, 100 = no bias-risk content found
    private String riskLevel;                // LOW, MEDIUM, HIGH
    private Map<String, Integer> categoryBreakdown; // category -> flag count
    private List<BiasFlag> flags;
    private String summary;
}
