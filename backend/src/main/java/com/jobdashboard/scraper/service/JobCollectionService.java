package com.jobdashboard.scraper.service;

import com.jobdashboard.job.domain.Job;
import com.jobdashboard.job.repository.JobRepository;
import com.jobdashboard.scraper.client.GreenhouseJobScraper;
import com.jobdashboard.scraper.config.ScraperProperties;
import com.jobdashboard.scraper.dto.GreenhouseJobDto;
import com.jobdashboard.scraper.mapper.JobMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Orchestrates the full job collection pipeline.
 *
 * Pipeline:
 *   1. Fetch raw DTOs via GreenhouseJobScraper
 *   2. Sort by firstPublished DESC
 *   3. Limit to configured count (default 15)
 *   4. Deduplicate against DB by greenhouse_job_id
 *   5. Map DTOs to Job entities via JobMapper
 *   6. Persist new jobs
 *
 * No department or employment-type filtering — we take the most recent
 * jobs from the board regardless of category. The limit + recency sort
 * is sufficient for the assignment.
 *
 * This is the only scraper class that interacts with the database.
 */
@Service
public class JobCollectionService {

    private static final Logger log = LoggerFactory.getLogger(JobCollectionService.class);

    private final GreenhouseJobScraper scraper;
    private final JobMapper jobMapper;
    private final JobRepository jobRepository;
    private final ScraperProperties properties;

    public JobCollectionService(GreenhouseJobScraper scraper,
                                JobMapper jobMapper,
                                JobRepository jobRepository,
                                ScraperProperties properties) {
        this.scraper = scraper;
        this.jobMapper = jobMapper;
        this.jobRepository = jobRepository;
        this.properties = properties;
    }

    /**
     * Runs the full collection pipeline.
     *
     * @return list of newly persisted Job entities (excludes duplicates that were skipped)
     */
    @Transactional
    public List<Job> collect() {
        // Step 1: Fetch
        List<GreenhouseJobDto> allJobs = scraper.fetchJobs();
        log.info("Fetched {} total jobs from Greenhouse", allJobs.size());

        // Step 2 + 3: Sort by most recently published, then limit
        List<GreenhouseJobDto> candidates = allJobs.stream()
                .sorted(Comparator.comparing(
                        GreenhouseJobDto::getFirstPublished,
                        Comparator.nullsLast(Comparator.reverseOrder())
                ))
                .limit(properties.getJobLimit())
                .toList();

        log.info("Selected {} jobs after sort+limit (limit={})",
                candidates.size(), properties.getJobLimit());

        // Steps 4–6: Deduplicate, map, persist
        List<Job> newJobs = new ArrayList<>();

        for (GreenhouseJobDto dto : candidates) {
            if (jobRepository.existsByGreenhouseJobId(dto.getId())) {
                log.debug("Skipping duplicate: id={} title='{}'", dto.getId(), dto.getTitle());
                continue;
            }

            Job saved = jobRepository.save(jobMapper.toJob(dto));
            newJobs.add(saved);
            log.debug("Persisted: id={} title='{}'", saved.getGreenhouseJobId(), saved.getJobTitle());
        }

        log.info("Collection complete — {} new jobs persisted, {} duplicates skipped",
                newJobs.size(), candidates.size() - newJobs.size());

        return newJobs;
    }
}
