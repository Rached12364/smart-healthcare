package com.msd.healthcare.orchestrator;

import com.msd.healthcare.orchestrator.Dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Workflow : prise en charge automatisee d'une alerte medicale a domicile.
 * 1) alerte gRPC  2) droits SOAP  3) urgence REST  4) fiche d'intervention GraphQL.
 * Chaque etape est isolee : un echec est trace mais n'empeche jamais l'envoi des secours.
 */
@Service
public class WorkflowService {
    private static final Logger LOG = LoggerFactory.getLogger(WorkflowService.class);

    private final SoapClient soap;
    private final RestPortalClient rest;
    private final GraphQlClient graphql;
    private final InterventionHub hub;
    private final List<Intervention> history = new CopyOnWriteArrayList<>();

    public WorkflowService(SoapClient soap, RestPortalClient rest, GraphQlClient graphql, InterventionHub hub) {
        this.soap = soap;
        this.rest = rest;
        this.graphql = graphql;
        this.hub = hub;
    }

    public Intervention handle(AlertDto a) {
        LOG.info("Workflow demarre pour l'alerte {} ({} / {})", a.alertId(), a.type(), a.patientId());
        List<StepResult> steps = new ArrayList<>();
        boolean allOk = true;

        steps.add(new StepResult("1. Alerte temps reel", "gRPC", "OK", a.type() + " - " + a.message()));

        DroitsResult droits = null;
        try {
            droits = soap.verifierDroits(a.patientId(), "URG");
            steps.add(new StepResult("2. Dossier & couverture assurance", "SOAP", "OK",
                    droits.nomComplet() + " | " + droits.regime() + " | droit ouvert=" + droits.droitOuvert()
                            + " | taux=" + droits.taux() + " % | " + droits.message()));
        } catch (Exception e) {
            allOk = false;
            steps.add(new StepResult("2. Dossier & couverture assurance", "SOAP", "ECHEC", e.getMessage()));
        }

        UrgenceResult urgence = null;
        try {
            urgence = rest.declencherUrgence(a);
            steps.add(new StepResult("3. Creneau d'urgence / ambulance", "REST", "OK",
                    "RDV #" + urgence.rendezVousId() + " a " + urgence.creneau() + " | ambulance " + urgence.reference()));
        } catch (Exception e) {
            allOk = false;
            steps.add(new StepResult("3. Creneau d'urgence / ambulance", "REST", "ECHEC", e.getMessage()));
        }

        String ficheId = null;
        try {
            ficheId = graphql.publierFiche(a, droits, urgence);
            steps.add(new StepResult("4. Fiche d'intervention (tableau de bord)", "GraphQL", "OK", "Fiche " + ficheId + " creee"));
        } catch (Exception e) {
            allOk = false;
            steps.add(new StepResult("4. Fiche d'intervention (tableau de bord)", "GraphQL", "ECHEC", e.getMessage()));
        }

        Intervention i = new Intervention(UUID.randomUUID().toString().substring(0, 8), a, steps, ficheId,
                allOk ? "TRAITEE" : "PARTIELLE", Instant.now().toString());
        history.add(0, i);
        while (history.size() > 50) {
            history.remove(history.size() - 1);
        }
        hub.publish(i);
        return i;
    }

    public List<Intervention> history() {
        return List.copyOf(history);
    }
}
