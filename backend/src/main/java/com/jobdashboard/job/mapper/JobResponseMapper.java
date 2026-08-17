package com.jobdashboard.job.mapper;

import com.jobdashboard.job.domain.Job;
import com.jobdashboard.job.dto.JobResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class JobResponseMapper {

    public JobResponse toResponse(Job job) {
        return JobResponse.builder()
                .id(job.getId())
                .greenhouseJobId(job.getGreenhouseJobId())
                .jobTitle(job.getJobTitle())
                .company(job.getCompany())
                .location(job.getLocation())
                .jobDescription(job.getJobDescription())
                .jobUrl(job.getJobUrl())
                .applicationUrl(job.getApplicationUrl())
                .source(job.getSource())
                .status(job.getStatus())
                .screenshotPath(job.getScreenshotPath())
                .failureReason(job.getFailureReason())
                .firstPublishedAt(job.getFirstPublishedAt())
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .build();
    }

    public List<JobResponse> toResponseList(List<Job> jobs) {
        return jobs.stream().map(this::toResponse).toList();
    }
}
