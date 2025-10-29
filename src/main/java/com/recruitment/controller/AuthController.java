package com.recruitment.controller;

import com.recruitment.dto.ApiResponse;
import com.recruitment.dto.AuthResponse;
import com.recruitment.dto.LoginRequest;
import com.recruitment.dto.SignupRequest;
import com.recruitment.entity.User;
import com.recruitment.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Controller for authentication-related operations such as signup and login.
 */
@RestController
@RequestMapping
public class AuthController {

    /** Service for authentication operations */
    @Autowired
    private AuthService authService;

    /** Endpoint for user signup
     *
     * @param request SignupRequest containing user details
     * @return ApiResponse with the created User
     */
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<User>> signup(@Valid @RequestBody SignupRequest request) {
        User user = authService.signup(request);
        ApiResponse<User> response = ApiResponse.<User>builder()
                .success(true)
                .message("User registered successfully")
                .data(user)
                .build();
        return ResponseEntity.ok(response);
    }

    /** Endpoint for user login
     *
     * @param request LoginRequest containing email and password
     * @return ApiResponse with AuthResponse containing JWT token and user info
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        ApiResponse<AuthResponse> apiResponse = ApiResponse.<AuthResponse>builder()
                .success(true)
                .message("Login successful")
                .data(response)
                .build();
        return ResponseEntity.ok(apiResponse);
    }
}