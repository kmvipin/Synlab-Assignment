package com.recruitment.controller;

import com.recruitment.dto.ApiResponse;
import com.recruitment.dto.JobResponse;
import com.recruitment.dto.PageFilterRequest;
import com.recruitment.entity.User;
import com.recruitment.service.JobService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Controller for job-related endpoints accessible to general users.
 */
@RestController
@RequestMapping("/jobs")
public class JobController {

    /**
     * Service for job-related operations.
     */
    @Autowired
    private JobService jobService;

    /**
     * Endpoint to retrieve a paginated list of all available jobs with optional sorting.
     *
     * @param page          Page number (default is 1)
     * @param size          Number of items per page (default is 10, max is 100)
     * @param sortBy        Field to sort by (default is "modifiedDate")
     * @param sortDirection Sort direction ("ASC" or "DESC", default is "DESC")
     * @return ResponseEntity containing ApiResponse with a list of JobResponse
     */
    @GetMapping("/filter")
    public ResponseEntity<ApiResponse<List<JobResponse>>>
    getAllJobs(@RequestParam(defaultValue = "1")@Min(1) int page,
             @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
             @RequestParam(defaultValue = "modifiedDate") String sortBy,
             @RequestParam(defaultValue = "DESC") String sortDirection) {
        PageFilterRequest filterRequest = PageFilterRequest.builder()
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .build();
        Page<JobResponse> jobsPage = jobService.getAllJobs(filterRequest);
        ApiResponse<List<JobResponse>> response = ApiResponse.<List<JobResponse>>builder()
                .success(true)
                .message("Jobs retrieved successfully")
                .data(jobsPage.getContent())
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint for a user to apply to a specific job.
     *
     * @param jobId ID of the job to apply to
     * @param user  Authenticated user applying to the job
     * @return ResponseEntity containing ApiResponse indicating success or failure
     */
    @PostMapping("/apply")
    public ResponseEntity<ApiResponse<Void>> applyToJob(
            @RequestParam("job_id") Long jobId,
            @AuthenticationPrincipal User user) {
        jobService.applyToJob(jobId, user);
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(true)
                .message("Applied to job successfully")
                .data(null)
                .build();
        return ResponseEntity.ok(response);
    }
}