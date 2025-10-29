package com.recruitment.repository;

import com.recruitment.entity.Profile;
import com.recruitment.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
    Optional<Profile> findByApplicant(User applicant);
}