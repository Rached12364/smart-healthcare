package com.msd.healthcare.rest;

import com.msd.healthcare.rest.entities.Ordonnance;
import com.msd.healthcare.rest.entities.Patient;
import com.msd.healthcare.rest.entities.RendezVous;
import com.msd.healthcare.rest.repositories.OrdonnanceRepository;
import com.msd.healthcare.rest.repositories.PatientRepository;
import com.msd.healthcare.rest.repositories.RendezVousRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataSeeder implements CommandLineRunner {
    private final PatientRepository patients;
    private final RendezVousRepository rdvs;
    private final OrdonnanceRepository ordos;

    public DataSeeder(PatientRepository patients, RendezVousRepository rdvs, OrdonnanceRepository ordos) {
        this.patients = patients;
        this.rdvs = rdvs;
        this.ordos = ordos;
    }

    @Override
    public void run(String... args) {
        patients.save(new Patient("P001", "Ben Salah", "Ahmed", "ahmed.bensalah@mail.tn", "+21620111222", "Tunis", LocalDate.of(1958, 3, 14), "12345678-90"));
        patients.save(new Patient("P002", "Trabelsi", "Fatma", "fatma.trabelsi@mail.tn", "+21621333444", "Nabeul", LocalDate.of(1971, 7, 2), "23456789-01"));
        patients.save(new Patient("P003", "Gharbi", "Mohamed", "m.gharbi@mail.tn", "+21622555666", "Sousse", LocalDate.of(1965, 11, 25), "34567890-12"));
        patients.save(new Patient("P004", "Khelifi", "Sana", "sana.khelifi@mail.tn", "+21623777888", "Carthage", LocalDate.of(1950, 1, 30), "45678901-23"));

        LocalDate demain = LocalDate.now().plusDays(1);
        rdvs.save(new RendezVous(null, "P001", "Dr. Karray", "Cardiologie", demain.atTime(10, 0), "Controle cardiaque", "PLANIFIE"));
        rdvs.save(new RendezVous(null, "P002", "Dr. Mansour", "Pneumologie", demain.atTime(11, 0), "Suivi BPCO", "PLANIFIE"));

        ordos.save(new Ordonnance(null, "P001", LocalDate.now().minusDays(20), "Dr. Karray", "Bisoprolol 5mg 1cp/j ; Furosemide 40mg 1cp/j"));
        ordos.save(new Ordonnance(null, "P002", LocalDate.now().minusDays(10), "Dr. Mansour", "Salbutamol spray 2 bouffees si besoin ; Tiotropium 1/j"));
        ordos.save(new Ordonnance(null, "P003", LocalDate.now().minusDays(5), "Dr. Ben Youssef", "Metformine 850mg 2cp/j"));
    }
}
