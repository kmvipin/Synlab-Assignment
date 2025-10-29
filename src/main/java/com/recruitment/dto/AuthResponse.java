package com.recruitment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String type = "Bearer";
    private String email;
    private String userType;

    public AuthResponse(String token, String email, String userType) {
        this.token = token;
        this.email = email;
        this.userType = userType;
    }
}