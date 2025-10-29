package com.recruitment.service;

import com.recruitment.dto.ApplicantSummary;
import com.recruitment.dto.ProfileResponse;
import com.recruitment.entity.Profile;
import com.recruitment.entity.User;
import com.recruitment.repository.ProfileRepository;
import com.recruitment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for administrative operations related to applicants.
 */
@Service
@RequiredArgsConstructor
public class AdminService {

    /** Repository for user data access. */
    private final UserRepository userRepository;

    /** Repository for profile data access. */
    private final ProfileRepository profileRepository;

    /**
     * Retrieves a list of all applicants with their basic information.
     *
     * @return List of ApplicantSummary containing id, name, email, and profile headline.
     */
    public List<ApplicantSummary> getAllApplicants() {
        return userRepository.findAll().stream()
                .map(user -> {
                    ApplicantSummary summary = new ApplicantSummary();
                    summary.setId(user.getId());
                    summary.setName(user.getName());
                    summary.setEmail(user.getEmail());
                    summary.setProfileHeadline(user.getProfileHeadline());
                    return summary;
                })
                .collect(Collectors.toList());
    }

    /**
     * Retrieves detailed information of a specific applicant by their ID.
     *
     * @param applicantId The ID of the applicant.
     * @return ProfileResponse containing detailed profile information.
     */
    public ProfileResponse getApplicantDetails(Long applicantId) {
        User user = userRepository.findById(applicantId)
                .orElseThrow(() -> new RuntimeException("Applicant not found"));

        Profile profile = profileRepository.findByApplicant(user).orElse(null);

        ProfileResponse response = new ProfileResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setUserType(user.getUserType().name());
        response.setAddress(user.getAddress());
        response.setProfileHeadline(user.getProfileHeadline());

        if (profile != null) {
            response.setPhone(profile.getPhone());
            response.setResumeFileAddress(profile.getResumeFileAddress());
            response.setSkills(profile.getSkills());
            response.setEducation(profile.getEducation());
            response.setExperience(profile.getExperience());
        }

        return response;
    }
}