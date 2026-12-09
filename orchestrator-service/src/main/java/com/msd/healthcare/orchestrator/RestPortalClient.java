package com.msd.healthcare.orchestrator;

import com.fasterxml.jackson.databind.JsonNode;
import com.msd.healthcare.orchestrator.Dto.AlertDto;
import com.msd.healthcare.orchestrator.Dto.UrgenceResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class RestPortalClient {
    private final RestClient http = RestClient.create();
    private final String baseUrl;

    public RestPortalClient(@Value("${services.rest-url}") String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public UrgenceResult declencherUrgence(AlertDto a) {
        JsonNode n = http.post().uri(baseUrl + "/api/urgences")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("patientId", a.patientId(),
                        "motif", a.type() + " - " + a.message(),
                        "alerteId", a.alertId(),
                        "severite", a.severity()))
                .retrieve()
                .body(JsonNode.class);
        return new UrgenceResult(n.path("rendezVousId").asLong(), n.path("ambulanceDepechee").asBoolean(),
                n.path("referenceAmbulance").asText(), n.path("creneau").asText());
    }
}
