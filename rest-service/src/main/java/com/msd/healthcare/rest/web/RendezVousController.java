package com.msd.healthcare.rest.web;

import com.msd.healthcare.rest.entities.RendezVous;
import com.msd.healthcare.rest.repositories.RendezVousRepository;
import com.msd.healthcare.rest.services.RendezVousService;
import com.msd.healthcare.rest.services.RendezVousService.RendezVousRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/rendezvous")
public class RendezVousController {

    private final RendezVousService service;
    private final RendezVousRepository repo;

    public RendezVousController(RendezVousService service, RendezVousRepository repo) {
        this.service = service;
        this.repo = repo;
    }

    @GetMapping
    public List<RendezVous> list(@RequestParam(required = false) String patientId) {
        return patientId == null ? repo.findAll() : repo.findByPatientIdOrderByDateHeure(patientId);
    }

    @GetMapping("/{id}")
    public RendezVous one(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rendez-vous introuvable : " + id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RendezVous create(@RequestBody RendezVousRequest r) {
        return service.creer(r);
    }

    @PutMapping("/{id}")
    public RendezVous update(@PathVariable Long id, @RequestBody RendezVousRequest r) {
        return service.modifier(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Rendez-vous introuvable : " + id);
        }
        repo.deleteById(id);
    }
}
