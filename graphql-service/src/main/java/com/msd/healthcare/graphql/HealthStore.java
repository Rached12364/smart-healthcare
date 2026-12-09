package com.msd.healthcare.graphql;

import com.msd.healthcare.graphql.Models.*;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/** Stockage en memoire du tableau de bord (chaque microservice possede ses donnees). */
@Component
public class HealthStore {

    private final Map<String, Patient> patients = new ConcurrentHashMap<>();
    private final List<Constante> constantes = new CopyOnWriteArrayList<>();
    private final List<Alerte> alertes = new CopyOnWriteArrayList<>();
    private final List<Medicament> medicaments = new CopyOnWriteArrayList<>();
    private final List<FicheIntervention> fiches = new CopyOnWriteArrayList<>();
    private final AtomicInteger ficheSeq = new AtomicInteger(1000);

    public HealthStore() {
        patients.put("P001", new Patient("P001", "Ben Salah", "Ahmed", 68, "Cardiologie", "Insuffisance cardiaque", "ELEVE"));
        patients.put("P002", new Patient("P002", "Trabelsi", "Fatma", 55, "Pneumologie", "BPCO", "ELEVE"));
        patients.put("P003", new Patient("P003", "Gharbi", "Mohamed", 61, "Medecine interne", "Diabete type 2", "MODERE"));
        patients.put("P004", new Patient("P004", "Khelifi", "Sana", 76, "Cardiologie", "Hypertension arterielle", "FAIBLE"));

        medicaments.add(new Medicament("P001", "Bisoprolol 5mg", "1 comprime / jour"));
        medicaments.add(new Medicament("P001", "Furosemide 40mg", "1 comprime / jour"));
        medicaments.add(new Medicament("P002", "Salbutamol", "2 bouffees si besoin"));
        medicaments.add(new Medicament("P002", "Tiotropium", "1 prise / jour"));
        medicaments.add(new Medicament("P003", "Metformine 850mg", "2 comprimes / jour"));
        medicaments.add(new Medicament("P004", "Amlodipine 5mg", "1 comprime / jour"));

        Instant now = Instant.now();
        double[][] base = {{78, 96, 36.8}, {88, 93, 37.0}, {72, 97, 36.6}, {70, 98, 36.5}};
        String[] ids = {"P001", "P002", "P003", "P004"};
        for (int p = 0; p < ids.length; p++) {
            for (int i = 0; i < 8; i++) {
                constantes.add(new Constante(ids[p], now.minusSeconds(600L * (8 - i)).toString(),
                        base[p][0] + (i % 3) * 2, base[p][1] - (i % 2), base[p][2] + (i % 4) * 0.1));
            }
        }
        alertes.add(new Alerte("ALT-SEED01", "P001", "CRISE_CARDIAQUE", "CRITIQUE", "Tachycardie 152 bpm", now.minusSeconds(86400).toString()));
        alertes.add(new Alerte("ALT-SEED02", "P002", "DETRESSE_RESPIRATOIRE", "CRITIQUE", "SpO2 88 %", now.minusSeconds(7200).toString()));
    }

    public Patient patient(String id) {
        return patients.get(id);
    }

    public List<Patient> patients() {
        return patients.values().stream().sorted(Comparator.comparing(Patient::id)).toList();
    }

    public List<Constante> constantes(String patientId, int last) {
        return constantes.stream().filter(c -> c.patientId().equals(patientId))
                .sorted(Comparator.comparing(Constante::timestamp).reversed()).limit(Math.max(last, 0)).toList();
    }

    public List<Alerte> alertes() {
        return alertes.stream().sorted(Comparator.comparing(Alerte::timestamp).reversed()).toList();
    }

    public List<Alerte> alertes(String patientId) {
        return alertes().stream().filter(a -> a.patientId().equals(patientId)).toList();
    }

    public List<Medicament> medicaments(String patientId) {
        return medicaments.stream().filter(m -> m.patientId().equals(patientId)).toList();
    }

    public List<FicheIntervention> fiches() {
        return fiches.stream().sorted(Comparator.comparing(FicheIntervention::createdAt).reversed()).toList();
    }

    public Alerte addAlerte(AlerteInput in) {
        Alerte a = new Alerte(in.id(), in.patientId(), in.type(), in.severite(), in.message(),
                in.timestamp() != null ? in.timestamp() : Instant.now().toString());
        alertes.add(a);
        return a;
    }

    public FicheIntervention addFiche(FicheInterventionInput in) {
        Patient p = patients.get(in.patientId());
        if (p == null) {
            throw new IllegalArgumentException("Patient inconnu : " + in.patientId());
        }
        FicheIntervention f = new FicheIntervention("FI-" + ficheSeq.incrementAndGet(), in.patientId(), in.alerteId(),
                in.type(), in.severite(), in.message(), in.couvertureAssurance(), in.tauxRemboursement(),
                in.actionPrise(), in.rendezVousId(), "EN_COURS", Instant.now().toString());
        fiches.add(f);
        if ("CRITIQUE".equalsIgnoreCase(in.severite())) {
            patients.put(p.id(), new Patient(p.id(), p.nom(), p.prenom(), p.age(), p.service(), p.pathologie(), "CRITIQUE"));
        }
        return f;
    }
}
