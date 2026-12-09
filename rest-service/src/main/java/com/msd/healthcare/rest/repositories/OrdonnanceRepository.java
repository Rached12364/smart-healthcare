package com.msd.healthcare.rest.repositories;

import com.msd.healthcare.rest.entities.Ordonnance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrdonnanceRepository extends JpaRepository<Ordonnance, Long> {
    List<Ordonnance> findByPatientIdOrderByDateDesc(String patientId);
}
