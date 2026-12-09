package com.msd.healthcare.rest.web;

import com.msd.healthcare.rest.services.RendezVousService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/creneaux")
public class CreneauController {

    private final RendezVousService service;

    public CreneauController(RendezVousService service) {
        this.service = service;
    }

    @GetMapping("/medecins")
    public Map<String, String> medecins() {
        return RendezVousService.MEDECINS;
    }

    @GetMapping
    public List<LocalDateTime> libres(@RequestParam String medecin,
                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.creneauxLibres(medecin, date);
    }
}
