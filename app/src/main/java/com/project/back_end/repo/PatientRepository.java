package com.project.back_end.repo;

import com.project.back_end.models.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    /** Finds a patient by email address (derived query); null when none exists. */
    Patient findByEmail(String email);

    /** Finds a patient whose email or phone number matches; null when none exists. */
    Patient findByEmailOrPhone(String email, String phone);
}
