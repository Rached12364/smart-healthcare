package com.msd.healthcare.orchestrator;

import com.fasterxml.jackson.databind.JsonNode;
import com.msd.healthcare.orchestrator.Dto.AlertDto;
import com.msd.healthcare.orchestrator.Dto.DroitsResult;
import com.msd.healthcare.orchestrator.Dto.UrgenceResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class GraphQlClient {
    private final RestClient http = RestClient.create();
    private final String url;

    public GraphQlClient(@Value("${services.graphql-url}") String url) {
        this.url = url;
    }

    /** Enregistre l'alerte puis cree la fiche d'intervention enrichie ; retourne l'id de la fiche. */
    public String publierFiche(AlertDto a, DroitsResult droits, UrgenceResult urgence) {
        Map<String, Object> alerte = new LinkedHashMap<>();
        alerte.put("id", a.alertId());
        alerte.put("patientId", a.patientId());
        alerte.put("type", a.type());
        alerte.put("severite", a.severity());
        alerte.put("message", a.message());
        alerte.put("timestamp", a.timestamp());
        gql("mutation($a: AlerteInput!){ ajouterAlerte(input:$a){ id } }", Map.of("a", alerte));

        Map<String, Object> fiche = new LinkedHashMap<>();
        fiche.put("patientId", a.patientId());
        fiche.put("alerteId", a.alertId());
        fiche.put("type", a.type());
        fiche.put("severite", a.severity());
        fiche.put("message", a.message());
        fiche.put("couvertureAssurance", droits == null ? "INDETERMINEE" : (droits.droitOuvert() ? "COUVERT" : "NON_COUVERT"));
        fiche.put("tauxRemboursement", droits == null ? 0 : droits.taux());
        fiche.put("actionPrise", urgence == null
                ? "Aucune action automatique (service REST indisponible)"
                : "Ambulance " + urgence.reference() + " depechee + creneau d'urgence " + urgence.creneau());
        fiche.put("rendezVousId", urgence == null ? null : String.valueOf(urgence.rendezVousId()));

        JsonNode r = gql("mutation($f: FicheInterventionInput!){ creerFicheIntervention(input:$f){ id statut } }", Map.of("f", fiche));
        return r.path("data").path("creerFicheIntervention").path("id").asText();
    }

    private JsonNode gql(String query, Map<String, Object> variables) {
        JsonNode r = http.post().uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("query", query, "variables", variables))
                .retrieve()
                .body(JsonNode.class);
        if (r != null && r.has("errors")) {
            throw new IllegalStateException("GraphQL : " + r.get("errors"));
        }
        return r;
    }
}
