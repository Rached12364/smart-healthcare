package com.msd.healthcare.rest.repositories;

import com.msd.healthcare.rest.entities.RendezVous;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {
    List<RendezVous> findByPatientIdOrderByDateHeure(String patientId);

    List<RendezVous> findByMedecinAndDateHeure(String medecin, LocalDateTime dateHeure);

    List<RendezVous> findByMedecinAndDateHeureBetween(String medecin, LocalDateTime from, LocalDateTime to);
}
