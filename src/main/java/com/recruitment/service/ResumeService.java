package com.recruitment.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.dto.ResumeParserResponse;
import com.recruitment.entity.Profile;
import com.recruitment.entity.User;
import com.recruitment.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Collectors;

/**
 * Service for handling resume uploads and parsing.
 */
@Service
@RequiredArgsConstructor
public class ResumeService {

    /**
     * Repository for Profile entities.
     */
    private final ProfileRepository profileRepository;

    /**
     * URL of the third-party resume parsing API.
     */
    @Value("${resume.parser.api.url}")
    private String apiUrl;

    @Value("${resume.parser.api.key}")
    private String apiKey;

    @Value("${file.upload.dir}")
    private String uploadDir;

    /**
     * Uploads and parses a resume file for the given user.
     *
     * @param file The resume file to upload.
     * @param user The user uploading the resume.
     * @return The updated Profile entity.
     */
    public Profile uploadResume(MultipartFile file, User user){
        // Validate file type
        String contentType = file.getContentType();
        if (!contentType.equals("application/pdf") &&
                !contentType.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document")) {
            throw new RuntimeException("Only PDF and DOCX files are allowed");
        }

        // Create upload directory
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            try {
                Files.createDirectories(uploadPath);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        // Save file
        String fileName = user.getId() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);
        try {
            file.transferTo(filePath.toFile());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // Parse resume using third-party API
        ResumeParserResponse parsedData = parseResume(filePath.toFile());

        // Create or update profile
        Profile profile = profileRepository.findByApplicant(user)
                .orElse(new Profile());

        profile.setApplicant(user);
        profile.setResumeFileAddress(filePath.toString());

        if (parsedData != null)
            setProfile(profile,parsedData);


        return profileRepository.save(profile);
    }

    /**
     * Sets profile fields based on parsed resume data.
     *
     * @param profile    The Profile entity to update.
     * @param parsedData The parsed resume data.
     */
    private void setProfile(Profile profile, ResumeParserResponse parsedData) {
        profile.setName(parsedData.getName());
        profile.setEmail(parsedData.getEmail());
        profile.setPhone(parsedData.getPhone());

        if (parsedData.getSkills() != null) {
            profile.setSkills(String.join(", ", parsedData.getSkills()));
        }

        if (parsedData.getEducation() != null) {
            profile.setEducation(parsedData.getEducation().stream()
                    .map(ResumeParserResponse.Education::getName)
                    .collect(Collectors.joining(", ")));
        }

        if (parsedData.getExperience() != null) {
            profile.setExperience(parsedData.getExperience().stream()
                    .map(exp -> exp.getName() +
                            (exp.getDates() != null ? " (" + String.join(" - ", exp.getDates()) + ")" : ""))
                    .collect(Collectors.joining(", ")));
        }
    }

    /**
     * Parses a resume file using a third-party API.
     *
     * @param file The resume file to parse.
     * @return The parsed resume data.
     */
    private ResumeParserResponse parseResume(File file) {
        try {
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/octet-stream");
            conn.setRequestProperty("apikey", apiKey);
            conn.setDoOutput(true);

            // Send file
            try (FileInputStream fis = new FileInputStream(file);
                 OutputStream os = conn.getOutputStream()) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
            }

            // Read response
            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream()))) {
                    String response = br.lines().collect(Collectors.joining());
                    ObjectMapper mapper = new ObjectMapper();
                    return mapper.readValue(response, ResumeParserResponse.class);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}