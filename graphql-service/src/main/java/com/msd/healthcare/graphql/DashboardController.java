package com.msd.healthcare.graphql;

import com.msd.healthcare.graphql.Models.*;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class DashboardController {

    private final HealthStore store;

    public DashboardController(HealthStore store) {
        this.store = store;
    }

    // ----- Queries -----
    @QueryMapping
    public Patient patientById(@Argument String id) {
        return store.patient(id);
    }

    @QueryMapping
    public List<Patient> patients(@Argument String service, @Argument String pathologie, @Argument String risque) {
        return store.patients().stream()
                .filter(p -> service == null || p.service().equalsIgnoreCase(service))
                .filter(p -> pathologie == null || p.pathologie().toLowerCase().contains(pathologie.toLowerCase()))
                .filter(p -> risque == null || p.risque().equalsIgnoreCase(risque))
                .toList();
    }

    @QueryMapping
    public List<Alerte> alertesRecentes(@Argument Integer limit) {
        return store.alertes().stream().limit(limit == null ? 10 : limit).toList();
    }

    @QueryMapping
    public List<FicheIntervention> fichesIntervention() {
        return store.fiches();
    }

    @QueryMapping
    public FicheIntervention ficheInterventionById(@Argument String id) {
        return store.fiches().stream().filter(f -> f.id().equals(id)).findFirst().orElse(null);
    }

    // ----- Resolveurs de champs : seules les donnees demandees sont chargees -----
    @SchemaMapping(typeName = "Patient")
    public List<Constante> constantes(Patient p, @Argument Integer last) {
        return store.constantes(p.id(), last == null ? 5 : last);
    }

    @SchemaMapping(typeName = "Patient")
    public List<Alerte> alertes(Patient p) {
        return store.alertes(p.id());
    }

    @SchemaMapping(typeName = "Patient")
    public List<Medicament> traitement(Patient p) {
        return store.medicaments(p.id());
    }

    @SchemaMapping(typeName = "FicheIntervention")
    public Patient patient(FicheIntervention f) {
        return store.patient(f.patientId());
    }

    // ----- Mutations (appelees par l'orchestrateur) -----
    @MutationMapping
    public Alerte ajouterAlerte(@Argument AlerteInput input) {
        return store.addAlerte(input);
    }

    @MutationMapping
    public FicheIntervention creerFicheIntervention(@Argument FicheInterventionInput input) {
        return store.addFiche(input);
    }
}
