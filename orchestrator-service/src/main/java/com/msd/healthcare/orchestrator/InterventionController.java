package com.msd.healthcare.orchestrator;

import com.msd.healthcare.orchestrator.Dto.AlertDto;
import com.msd.healthcare.orchestrator.Dto.Intervention;
import com.msd.healthcare.orchestrator.Dto.SimulateRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/orchestrator")
public class InterventionController {
    private static final Pattern ID = Pattern.compile("[A-Za-z0-9_-]{1,20}");

    private final WorkflowService workflow;
    private final InterventionHub hub;

    public InterventionController(WorkflowService workflow, InterventionHub hub) {
        this.workflow = workflow;
        this.hub = hub;
    }

    @GetMapping("/interventions")
    public List<Intervention> interventions() {
        return workflow.history();
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return hub.subscribe();
    }

    /** Declenche le workflow sans passer par le capteur (demo / tests). */
    @PostMapping("/simulate-alert")
    public Intervention simulate(@RequestBody SimulateRequest req) {
        if (req == null || req.patientId() == null || !ID.matcher(req.patientId()).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "patientId invalide");
        }
        String type = req.type() == null || !ID.matcher(req.type()).matches() ? "CRISE_CARDIAQUE" : req.type();
        AlertDto a = new AlertDto("ALT-SIM-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(),
                req.patientId(), type, "CRITIQUE", "Alerte simulee depuis le client web", 0, Instant.now().toString());
        return workflow.handle(a);
    }
}
