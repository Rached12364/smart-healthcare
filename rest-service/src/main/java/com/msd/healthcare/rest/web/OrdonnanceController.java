package com.msd.healthcare.rest.web;

import com.msd.healthcare.rest.entities.Ordonnance;
import com.msd.healthcare.rest.repositories.OrdonnanceRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ordonnances")
public class OrdonnanceController {
    private final OrdonnanceRepository repo;

    public OrdonnanceController(OrdonnanceRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Ordonnance> byPatient(@RequestParam String patientId) {
        return repo.findByPatientIdOrderByDateDesc(patientId);
    }
}
