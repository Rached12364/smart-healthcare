package com.msd.healthcare.orchestrator;

import java.util.List;

public final class Dto {
    private Dto() {
    }

    public record AlertDto(String alertId, String patientId, String type, String severity,
                           String message, double value, String timestamp) {
    }

    public record StepResult(String step, String protocol, String status, String detail) {
    }

    public record Intervention(String id, AlertDto alert, List<StepResult> steps, String ficheId,
                               String statutGlobal, String createdAt) {
    }

    public record DroitsResult(boolean droitOuvert, int taux, String regime, String message, String nomComplet) {
    }

    public record UrgenceResult(long rendezVousId, boolean ambulance, String reference, String creneau) {
    }

    public record SimulateRequest(String patientId, String type) {
    }
}
