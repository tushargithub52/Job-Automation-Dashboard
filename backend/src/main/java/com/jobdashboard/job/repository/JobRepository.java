package com.jobdashboard.job.repository;

import com.jobdashboard.job.domain.ApplicationStatus;
import com.jobdashboard.job.domain.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    /** Used for deduplication check before inserting a scraped job */
    boolean existsByGreenhouseJobId(Long greenhouseJobId);

    /** Used for deduplication — find existing record to skip or update */
    Optional<Job> findByGreenhouseJobId(Long greenhouseJobId);

    /** Dashboard search by title */
    @Query("SELECT j FROM Job j WHERE LOWER(j.jobTitle) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Job> searchByTitle(@Param("query") String query);

    /** Filter by status for Apply to All progress tracking */
    List<Job> findByStatus(ApplicationStatus status);

    /** Used by Apply to All — get all jobs that haven't been processed yet */
    List<Job> findByStatusIn(List<ApplicationStatus> statuses);
}
