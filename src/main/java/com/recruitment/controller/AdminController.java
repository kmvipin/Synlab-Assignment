package com.recruitment.controller;

import com.recruitment.dto.*;
import com.recruitment.entity.Job;
import com.recruitment.entity.User;
import com.recruitment.service.AdminService;
import com.recruitment.service.JobService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Controller for admin-related operations such as creating jobs,
 * fetching job details, and managing applicants.
 */
@RestController
@RequestMapping("/admin")
public class AdminController {

    /** Service for job-related operations */
    @Autowired
    private JobService jobService;

    /** Service for admin-related operations */
    @Autowired
    private AdminService adminService;

    /** Endpoint to create a new job
     *
     * @param request
     * @param admin
     * @return
     */
    @PostMapping("/job")
    public ResponseEntity<?> createJob(
            @Valid @RequestBody JobRequest request,
            @AuthenticationPrincipal User admin) {

        Job job = jobService.createJob(request, admin);
        ApiResponse<Job> response = ApiResponse.<Job>builder()
                .success(true)
                .message("Job created successfully")
                .data(job)
                .build();
        return ResponseEntity.ok(response);
    }

    /** Endpoint to get details of a specific job
     *
     * @param jobId
     * @return
     */
    @GetMapping("/job/{job_id}")
    public ResponseEntity<ApiResponse<JobResponse>> getJobDetails(@PathVariable("job_id") Long jobId) {
        JobResponse response = jobService.getJobById(jobId);
        ApiResponse<JobResponse> apiResponse = ApiResponse.<JobResponse>builder()
                .success(true)
                .message("Job details fetched successfully")
                .data(response)
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    /** Endpoint to get all applicants
     *
     * @return
     */
    @GetMapping("/applicants")
    public ResponseEntity<ApiResponse<List<ApplicantSummary>>> getAllApplicants() {
        List<ApplicantSummary> applicants = adminService.getAllApplicants();
        ApiResponse<List<ApplicantSummary>> response = ApiResponse.<List<ApplicantSummary>>builder()
                .success(true)
                .message("Applicants fetched successfully")
                .data(applicants)
                .build();
        return ResponseEntity.ok(response);
    }

    /** Endpoint to get details of a specific applicant
     *
     * @param applicantId
     * @return
     */
    @GetMapping("/applicant/{applicant_id}")
    public ResponseEntity<ApiResponse<ProfileResponse>> getApplicantDetails(
            @PathVariable("applicant_id") Long applicantId) {
        ProfileResponse profileResponse = adminService.getApplicantDetails(applicantId);
        ApiResponse<ProfileResponse> response = ApiResponse.<ProfileResponse>builder()
                .success(true)
                .message("Applicant details fetched successfully")
                .data(profileResponse)
                .build();
        return ResponseEntity.ok(response);
    }
}