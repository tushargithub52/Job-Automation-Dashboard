package com.jobdashboard.candidate.controller;

import com.jobdashboard.candidate.dto.CandidateProfile;
import com.jobdashboard.candidate.service.CandidateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * GET /api/candidate → returns the loaded candidate profile
 */
@RestController
@RequestMapping("/api/candidate")
@CrossOrigin(origins = "*")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @GetMapping
    public ResponseEntity<CandidateProfile> getCandidate() {
        return ResponseEntity.ok(candidateService.getProfile());
    }
}
