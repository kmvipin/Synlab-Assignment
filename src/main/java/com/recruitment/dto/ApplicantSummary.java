package com.recruitment.dto;

import lombok.Data;

@Data
public class ApplicantSummary {
    private Long id;
    private String name;
    private String email;
    private String profileHeadline;
}