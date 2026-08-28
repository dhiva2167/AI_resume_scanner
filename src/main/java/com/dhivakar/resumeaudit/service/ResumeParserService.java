package com.dhivakar.resumeaudit.service;

import com.dhivakar.resumeaudit.exception.ResumeParsingException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Extracts plain text from an uploaded resume. Supports .pdf, .docx, and .txt -
 * anything else is rejected up front rather than silently mis-parsed.
 */
@Service
public class ResumeParserService {

    private static final int MIN_MEANINGFUL_LENGTH = 50;

    public String extractText(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("No resume file was uploaded.");
        }

        String filename = file.getOriginalFilename() == null
                ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);

        String text;
        if (filename.endsWith(".pdf")) {
            text = extractFromPdf(file);
        } else if (filename.endsWith(".docx")) {
            text = extractFromDocx(file);
        } else if (filename.endsWith(".txt")) {
            text = extractFromTxt(file);
        } else {
            throw new IllegalArgumentException(
                    "Unsupported file type. Please upload a .pdf, .docx, or .txt resume.");
        }

        if (text.trim().length() < MIN_MEANINGFUL_LENGTH) {
            throw new ResumeParsingException(
                    "Extracted text was too short to audit. The file may be a scanned image without a text layer.");
        }
        return text.trim();
    }

    private String extractFromPdf(MultipartFile file) {
        try (InputStream in = file.getInputStream();
             PDDocument document = Loader.loadPDF(in.readAllBytes())) {
            return new PDFTextStripper().getText(document);
        } catch (IOException e) {
            throw new ResumeParsingException("Failed to read PDF resume: " + e.getMessage(), e);
        }
    }

    private String extractFromDocx(MultipartFile file) {
        try (InputStream in = file.getInputStream();
             XWPFDocument document = new XWPFDocument(in);
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
            return extractor.getText();
        } catch (IOException e) {
            throw new ResumeParsingException("Failed to read DOCX resume: " + e.getMessage(), e);
        }
    }

    private String extractFromTxt(MultipartFile file) {
        try {
            return new String(file.getBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ResumeParsingException("Failed to read TXT resume: " + e.getMessage(), e);
        }
    }
}
