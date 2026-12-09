package com.msd.healthcare.rest.repositories;

import com.msd.healthcare.rest.entities.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, String> {
}
