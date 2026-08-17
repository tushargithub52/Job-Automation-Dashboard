package com.jobdashboard.candidate.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobdashboard.candidate.dto.CandidateProfile;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;

/**
 * Loads and serves the candidate profile from the JSON file.
 * The profile is loaded once at startup and cached in memory.
 */
@Service
public class CandidateService {

    private static final Logger log = LoggerFactory.getLogger(CandidateService.class);

    private final ObjectMapper objectMapper;

    @Value("${candidate.profile-path:../data/candidate.json}")
    private String profilePath;

    private CandidateProfile cachedProfile;

    public CandidateService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void loadProfile() {
        try {
            File file = new File(profilePath);
            if (!file.exists()) {
                log.warn("Candidate profile not found at: {}. Using empty profile.", profilePath);
                cachedProfile = new CandidateProfile();
                return;
            }
            cachedProfile = objectMapper.readValue(file, CandidateProfile.class);
            log.info("Loaded candidate profile for: {} {}",
                    cachedProfile.getFirstName(), cachedProfile.getLastName());
        } catch (IOException e) {
            log.error("Failed to load candidate profile from {}: {}", profilePath, e.getMessage());
            cachedProfile = new CandidateProfile();
        }
    }

    public CandidateProfile getProfile() {
        return cachedProfile;
    }
}
