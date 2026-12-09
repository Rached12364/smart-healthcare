package com.msd.healthcare.graphql;

public final class Models {
    private Models() {
    }

    public record Patient(String id, String nom, String prenom, int age, String service, String pathologie, String risque) {
    }

    public record Constante(String patientId, String timestamp, double frequenceCardiaque, double spo2, double temperature) {
    }

    public record Alerte(String id, String patientId, String type, String severite, String message, String timestamp) {
    }

    public record Medicament(String patientId, String nom, String posologie) {
    }

    public record FicheIntervention(String id, String patientId, String alerteId, String type, String severite,
                                    String message, String couvertureAssurance, Integer tauxRemboursement,
                                    String actionPrise, String rendezVousId, String statut, String createdAt) {
    }

    public record AlerteInput(String id, String patientId, String type, String severite, String message, String timestamp) {
    }

    public record FicheInterventionInput(String patientId, String alerteId, String type, String severite,
                                         String message, String couvertureAssurance, Integer tauxRemboursement,
                                         String actionPrise, String rendezVousId) {
    }
}
