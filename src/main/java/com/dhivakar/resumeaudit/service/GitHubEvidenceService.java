package com.dhivakar.resumeaudit.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class GitHubEvidenceService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${github.api.token:}")
    private String token;

    @Value("${github.api.base-url:https://api.github.com}")
    private String baseUrl;

    public GitHubEvidenceService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String fetchReadmes(String profileUrl) {
        String username = usernameFrom(profileUrl);
        if (username == null || token == null || token.isBlank()
            || token.equals("PASTE_GITHUB_TOKEN_HERE")) return "";

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.set("Accept", "application/vnd.github+json");
            headers.set("X-GitHub-Api-Version", "2022-11-28");
            HttpEntity<Void> request = new HttpEntity<>(headers);

            ResponseEntity<String> reposResponse = restTemplate.exchange(
                    baseUrl + "/users/" + username + "/repos?sort=pushed&per_page=5",
                    HttpMethod.GET, request, String.class);
            JsonNode repos = objectMapper.readTree(reposResponse.getBody());
            StringBuilder evidence = new StringBuilder();
            for (JsonNode repo : repos) {
                String owner = repo.path("owner").path("login").asText(username);
                String name = repo.path("name").asText();
                if (name.isBlank()) continue;
                ResponseEntity<String> readmeResponse = restTemplate.exchange(
                        baseUrl + "/repos/" + owner + "/" + name + "/readme",
                        HttpMethod.GET, request, String.class);
                JsonNode readme = objectMapper.readTree(readmeResponse.getBody());
                String encoded = readme.path("content").asText("").replaceAll("\\s", "");
                if (!encoded.isBlank()) {
                    evidence.append("\nRepository: ").append(name).append('\n')
                            .append(new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8));
                }
            }
            return evidence.toString();
        } catch (Exception ignored) {
            return "";
        }
    }

    private String usernameFrom(String profileUrl) {
        if (profileUrl == null || profileUrl.isBlank()) return null;
        String normalized = profileUrl.trim().replaceAll("/+$", "");
        if (!normalized.matches("https?://(www\\.)?github\\.com/[A-Za-z0-9-]+")) return null;
        return normalized.substring(normalized.lastIndexOf('/') + 1);
    }
}