package com.dhivakar.resumeaudit.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One instance of content that could bias a human reviewer.
 * Category set is intentionally broad - covers more than the obvious
 * age/gender axes, since real resumes leak bias signal in subtler ways
 * (address implying socioeconomic background, university prestige, etc).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BiasFlag {
    private String flaggedText;
    private String category;   // AGE, GENDER, ETHNICITY_NAME, MARITAL_FAMILY, DISABILITY,
                                // PHOTO_APPEARANCE, EMPLOYMENT_GAP, EDUCATION_PRESTIGE,
                                // ADDRESS_LOCATION, RELIGION_AFFILIATION, HOBBIES_UNRELATED, OTHER
    private String severity;   // LOW, MEDIUM, HIGH
    private String explanation;
    private String suggestion;
}
