package com.msd.healthcare.rest.services;

import com.msd.healthcare.rest.entities.Patient;
import com.msd.healthcare.rest.entities.RendezVous;
import com.msd.healthcare.rest.repositories.PatientRepository;
import com.msd.healthcare.rest.repositories.RendezVousRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RendezVousService {

    public record RendezVousRequest(String patientId, String medecin, String specialite,
                                    LocalDateTime dateHeure, String motif) {
    }

    public record UrgenceRequest(String patientId, String motif, String alerteId, String severite) {
    }

    public record UrgenceResponse(Long rendezVousId, String creneau, boolean ambulanceDepechee,
                                  String referenceAmbulance, String message) {
    }

    public static final Map<String, String> MEDECINS = Map.of(
            "Dr. Ben Youssef", "Medecine generale",
            "Dr. Karray", "Cardiologie",
            "Dr. Mansour", "Pneumologie");

    private final RendezVousRepository rdvRepo;
    private final PatientRepository patientRepo;

    public RendezVousService(RendezVousRepository rdvRepo, PatientRepository patientRepo) {
        this.rdvRepo = rdvRepo;
        this.patientRepo = patientRepo;
    }

    public RendezVous creer(RendezVousRequest r) {
        validate(r);
        patient(r.patientId());
        checkSlotFree(r.medecin(), r.dateHeure(), null);
        RendezVous rv = new RendezVous();
        apply(rv, r);
        rv.setPatientId(r.patientId());
        rv.setStatut("PLANIFIE");
        return rdvRepo.save(rv);
    }

    public RendezVous modifier(Long id, RendezVousRequest r) {
        RendezVous rv = rdvRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rendez-vous introuvable : " + id));
        validate(r);
        checkSlotFree(r.medecin(), r.dateHeure(), id);
        apply(rv, r);
        return rdvRepo.save(rv);
    }

    public List<LocalDateTime> creneauxLibres(String medecin, LocalDate date) {
        Set<LocalDateTime> pris = rdvRepo
                .findByMedecinAndDateHeureBetween(medecin, date.atStartOfDay(), date.plusDays(1).atStartOfDay())
                .stream().map(RendezVous::getDateHeure).collect(Collectors.toSet());
        LocalDateTime now = LocalDateTime.now();
        return java.util.stream.IntStream.rangeClosed(9, 16)
                .mapToObj(h -> date.atTime(h, 0))
                .filter(t -> t.isAfter(now) && !pris.contains(t))
                .toList();
    }

    /** Reserve un creneau d'urgence et declenche l'envoi d'une ambulance. */
    public UrgenceResponse urgence(UrgenceRequest u) {
        if (u == null || u.patientId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "patientId obligatoire");
        }
        patient(u.patientId());
        LocalDateTime creneau = LocalDateTime.now().plusMinutes(15).withSecond(0).withNano(0);
        RendezVous rv = new RendezVous();
        rv.setPatientId(u.patientId());
        rv.setMedecin("Urgentiste de garde");
        rv.setSpecialite("Urgences");
        rv.setDateHeure(creneau);
        rv.setMotif(u.motif() == null ? "Urgence" : u.motif());
        rv.setStatut("URGENCE");
        rv = rdvRepo.save(rv);
        String ref = "AMB-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return new UrgenceResponse(rv.getId(), creneau.toString(), true, ref,
                "Ambulance " + ref + " depechee, creneau d'urgence reserve");
    }

    private Patient patient(String id) {
        return patientRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient introuvable : " + id));
    }

    private void validate(RendezVousRequest r) {
        if (r == null || r.medecin() == null || r.dateHeure() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "medecin et dateHeure sont obligatoires");
        }
        if (r.dateHeure().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La date doit etre dans le futur");
        }
    }

    private void checkSlotFree(String medecin, LocalDateTime t, Long excludeId) {
        boolean pris = rdvRepo.findByMedecinAndDateHeure(medecin, t).stream()
                .anyMatch(x -> excludeId == null || !x.getId().equals(excludeId));
        if (pris) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Creneau deja reserve pour " + medecin + " a " + t);
        }
    }

    private void apply(RendezVous rv, RendezVousRequest r) {
        rv.setMedecin(r.medecin());
        rv.setSpecialite(r.specialite() != null ? r.specialite() : MEDECINS.getOrDefault(r.medecin(), "Medecine generale"));
        rv.setDateHeure(r.dateHeure());
        rv.setMotif(r.motif());
    }
}
