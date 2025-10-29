package com.recruitment.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class JobResponse {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime postedOn;
    private Integer totalApplications;
    private String companyName;
    private String postedByName;
    private List<ApplicantSummary> applicants;
}