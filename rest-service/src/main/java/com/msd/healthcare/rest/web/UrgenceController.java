package com.msd.healthcare.rest.web;

import com.msd.healthcare.rest.services.RendezVousService;
import com.msd.healthcare.rest.services.RendezVousService.UrgenceRequest;
import com.msd.healthcare.rest.services.RendezVousService.UrgenceResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Etape 3 du workflow d'orchestration : creneau d'urgence + envoi d'ambulance. */
@RestController
@RequestMapping("/api/urgences")
public class UrgenceController {
    private final RendezVousService service;

    public UrgenceController(RendezVousService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UrgenceResponse declencher(@RequestBody UrgenceRequest req) {
        return service.urgence(req);
    }
}
