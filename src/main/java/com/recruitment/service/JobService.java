package com.recruitment.service;

import com.recruitment.dto.*;
import com.recruitment.entity.Job;
import com.recruitment.entity.User;
import com.recruitment.repository.JobRepository;
import com.recruitment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for managing job postings and applications.
 */
@Service
@RequiredArgsConstructor
public class JobService {

    /**
     * Repository for Job entities.
     */
    private final JobRepository jobRepository;

    /**
     * Repository for User entities.
     */
    private final UserRepository userRepository;

    /**
     * Creates a new job posting.
     *
     * @param request The job request containing job details.
     * @param admin   The admin user creating the job.
     * @return The created Job entity.
     */
    public Job createJob(JobRequest request, User admin) {
        Job job = new Job();
        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setCompanyName(request.getCompanyName());
        job.setPostedOn(LocalDateTime.now());
        job.setPostedBy(admin);
        job.setTotalApplications(0);

        return jobRepository.save(job);
    }

    /**
     * Retrieves a job posting by its ID.
     *
     * @param jobId The ID of the job to retrieve.
     * @return The JobResponse containing job details.
     */
    public JobResponse getJobById(Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        return mapToResponse(job);
    }

    /**
     * Retrieves all job postings with pagination and sorting.
     *
     * @param request The page filter request containing pagination and sorting details.
     * @return A page of JobResponse containing job details.
     */
    public Page<JobResponse> getAllJobs(PageFilterRequest request) {
        Pageable pageable = PageRequest.of(
                request.getPage()-1,
                request.getSize(),
                Sort.by(
                        Sort.Direction.fromString(request.getSortDirection()),
                        request.getSortBy()
                )
        );
        Page<Job> jobsPage = jobRepository.findAll(pageable);
        List<JobResponse> responses = jobsPage.stream()
                .map(this::mapToResponse)
                .toList();
        return new PageImpl<>(responses, pageable, jobsPage.getTotalElements());
    }

    /**
     * Applies a user to a job posting.
     *
     * @param jobId     The ID of the job to apply to.
     * @param applicant The user applying for the job.
     */
    public void applyToJob(Long jobId, User applicant) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (job.getApplicants().contains(applicant)) {
            throw new RuntimeException("Already applied to this job");
        }

        job.getApplicants().add(applicant);
        job.setTotalApplications(job.getTotalApplications() + 1);
        jobRepository.save(job);
    }

    /**
     * Maps a Job entity to a JobResponse DTO.
     *
     * @param job The Job entity to map.
     * @return The JobResponse DTO.
     */
    private JobResponse mapToResponse(Job job) {
        JobResponse response = new JobResponse();
        response.setId(job.getId());
        response.setTitle(job.getTitle());
        response.setDescription(job.getDescription());
        response.setPostedOn(job.getPostedOn());
        response.setTotalApplications(job.getTotalApplications());
        response.setCompanyName(job.getCompanyName());
        response.setPostedByName(job.getPostedBy().getName());

        List<ApplicantSummary> applicants = job.getApplicants().stream()
                .map(user -> {
                    ApplicantSummary summary = new ApplicantSummary();
                    summary.setId(user.getId());
                    summary.setName(user.getName());
                    summary.setEmail(user.getEmail());
                    summary.setProfileHeadline(user.getProfileHeadline());
                    return summary;
                })
                .collect(Collectors.toList());
        response.setApplicants(applicants);

        return response;
    }
}