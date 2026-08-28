package com.dhivakar.resumeaudit.service;

import com.dhivakar.resumeaudit.dto.BiasFlag;
import com.dhivakar.resumeaudit.dto.BiasReport;
import org.springframework.stereotype.Service;

/**
 * Builds an anonymized version of the resume by replacing each flagged phrase
 * with a "[REDACTED:CATEGORY]" marker.
 *
 * This is done with plain string replacement rather than asking the LLM to
 * rewrite the whole document. Two reasons: (1) an LLM asked to reproduce a
 * long document verbatim except for a few spans is exactly the kind of task
 * that invites silent truncation or paraphrasing elsewhere in the text, and
 * (2) it's deterministic and auditable - you can see exactly what rule fired
 * for every change, which matters for a tool whose whole job is fairness.
 */
@Service
public class RedactionService {

    public String redact(String originalText, BiasReport report) {
        if (report.getFlags() == null || report.getFlags().isEmpty()) {
            return originalText;
        }

        String redacted = originalText;
        for (BiasFlag flag : report.getFlags()) {
            String target = flag.getFlaggedText();
            if (target == null || target.isBlank()) {
                continue;
            }
            String marker = "[REDACTED:" + safeCategory(flag.getCategory()) + "]";
            redacted = redacted.replace(target, marker);
        }
        return redacted;
    }

    private String safeCategory(String category) {
        return (category == null || category.isBlank()) ? "OTHER" : category;
    }
}
