package com.recruitment.service;

import com.recruitment.dto.AuthResponse;
import com.recruitment.dto.LoginRequest;
import com.recruitment.dto.SignupRequest;
import com.recruitment.entity.User;
import com.recruitment.repository.UserRepository;
import com.recruitment.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Service class for handling authentication-related operations such as signup and login.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    /** Repository for user data access. */
    private final UserRepository userRepository;

    /** Password encoder for hashing passwords. */
    private final PasswordEncoder passwordEncoder;

    /** Utility for generating JWT tokens. */
    private final JwtUtil jwtUtil;

    /**
     * Registers a new user based on the provided signup request.
     *
     * @param request The signup request containing user details.
     * @return The registered user entity.
     * @throws RuntimeException if the email already exists.
     */
    public User signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setUserType(User.UserType.valueOf(request.getUserType().toUpperCase()));
        user.setProfileHeadline(request.getProfileHeadline());
        user.setAddress(request.getAddress());

        return userRepository.save(user);
    }

    /**
     * Authenticates a user based on the provided login request.
     *
     * @param request The login request containing email and password.
     * @return An authentication response containing the JWT token and user details.
     * @throws RuntimeException if the credentials are invalid.
     */
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(user.getEmail());
        return new AuthResponse(token, user.getEmail(), user.getUserType().name());
    }
}