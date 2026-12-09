package com.msd.healthcare.rest.web;

import com.msd.healthcare.rest.entities.Patient;
import com.msd.healthcare.rest.repositories.PatientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    public record PatientUpdate(String email, String telephone, String adresse) {
    }

    private final PatientRepository repo;

    public PatientController(PatientRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Patient> all() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public Patient one(@PathVariable String id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient introuvable : " + id));
    }

    /** Mise a jour du profil et des coordonnees (seuls les champs non nuls sont modifies). */
    @PutMapping("/{id}")
    public Patient update(@PathVariable String id, @RequestBody PatientUpdate u) {
        Patient p = one(id);
        if (u.email() != null) p.setEmail(u.email());
        if (u.telephone() != null) p.setTelephone(u.telephone());
        if (u.adresse() != null) p.setAdresse(u.adresse());
        return repo.save(p);
    }
}
