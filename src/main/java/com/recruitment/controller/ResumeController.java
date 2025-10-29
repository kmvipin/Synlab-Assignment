package com.recruitment.controller;

import com.recruitment.dto.ApiResponse;
import com.recruitment.entity.Profile;
import com.recruitment.entity.User;
import com.recruitment.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

    @PostMapping("/uploadResume")
    public ResponseEntity<ApiResponse<Profile>> uploadResume(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal User user) {
        Profile profile = resumeService.uploadResume(file, user);
        ApiResponse<Profile> response = ApiResponse.<Profile>builder()
                .success(true)
                .message("Resume uploaded and processed successfully")
                .data(profile)
                .build();
        return ResponseEntity.ok(response);
    }
}