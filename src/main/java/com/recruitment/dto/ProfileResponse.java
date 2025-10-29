package com.recruitment.dto;

import lombok.Data;

@Data
public class ProfileResponse {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String resumeFileAddress;
    private String skills;
    private String education;
    private String experience;
    private String userType;
    private String address;
    private String profileHeadline;
}