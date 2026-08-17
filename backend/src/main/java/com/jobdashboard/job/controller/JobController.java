package com.jobdashboard.job.controller;

import com.jobdashboard.job.domain.Job;
import com.jobdashboard.job.dto.JobResponse;
import com.jobdashboard.job.dto.ScrapeResponse;
import com.jobdashboard.job.mapper.JobResponseMapper;
import com.jobdashboard.job.repository.JobRepository;
import com.jobdashboard.scraper.service.JobCollectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "*")
public class JobController {

    private static final Logger log = LoggerFactory.getLogger(JobController.class);

    private final JobRepository jobRepository;
    private final JobCollectionService jobCollectionService;
    private final JobResponseMapper jobResponseMapper;

    public JobController(JobRepository jobRepository,
                         JobCollectionService jobCollectionService,
                         JobResponseMapper jobResponseMapper) {
        this.jobRepository = jobRepository;
        this.jobCollectionService = jobCollectionService;
        this.jobResponseMapper = jobResponseMapper;
    }

    /** GET /api/jobs?search=engineer */
    @GetMapping
    public ResponseEntity<List<JobResponse>> getAllJobs(
            @RequestParam(required = false) String search) {

        List<Job> jobs = (search != null && !search.isBlank())
                ? jobRepository.searchByTitle(search.trim())
                : jobRepository.findAll();

        return ResponseEntity.ok(jobResponseMapper.toResponseList(jobs));
    }

    /** GET /api/jobs/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<JobResponse> getJobById(@PathVariable Long id) {
        return jobRepository.findById(id)
                .map(jobResponseMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** POST /api/jobs/scrape */
    @PostMapping("/scrape")
    public ResponseEntity<ScrapeResponse> scrapeJobs() {
        log.info("Scrape triggered via API");

        long before = jobRepository.count();
        List<Job> newJobs = jobCollectionService.collect();
        long after = jobRepository.count();

        ScrapeResponse response = ScrapeResponse.builder()
                .newJobsFound(newJobs.size())
                .duplicatesSkipped(Math.max(0, newJobs.size() - (int)(after - before)))
                .message(newJobs.isEmpty()
                        ? "No new jobs found. All scraped jobs already exist."
                        : String.format("Successfully collected %d new jobs.", newJobs.size()))
                .newJobs(jobResponseMapper.toResponseList(newJobs))
                .build();

        return ResponseEntity.ok(response);
    }
}
