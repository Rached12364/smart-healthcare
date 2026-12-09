package com.msd.healthcare.soap.data;

import com.msd.healthcare.soap.model.ActeMedical;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Base "legacy" simulee : assures CNAM, nomenclature des actes (lettres-cles) et historique certifie.
 * Les tarifs sont fournis a titre illustratif.
 */
public final class CnamData {

    public record Assure(String patientId, String nomComplet, String numeroCnam, String regime,
                         boolean droitsOuverts, String motifSuspension) {
    }

    public record Acte(String code, String libelle, double tarif, int taux) {
    }

    public static final Map<String, Assure> ASSURES = new LinkedHashMap<>();
    public static final Map<String, Acte> ACTES = new LinkedHashMap<>();
    public static final Map<String, List<ActeMedical>> HISTORIQUE = new ConcurrentHashMap<>();

    static {
        ASSURES.put("P001", new Assure("P001", "Ahmed Ben Salah", "12345678-90", "CNAM - Salarie prive", true, null));
        ASSURES.put("P002", new Assure("P002", "Fatma Trabelsi", "23456789-01", "CNAM - Salarie public", true, null));
        ASSURES.put("P003", new Assure("P003", "Mohamed Gharbi", "34567890-12", "CNAM - Non salarie", false,
                "Cotisations non a jour : droits suspendus"));
        ASSURES.put("P004", new Assure("P004", "Sana Khelifi", "45678901-23", "CNAM - Retraite", true, null));

        ACTES.put("C", new Acte("C", "Consultation medecin generaliste", 30.0, 80));
        ACTES.put("CS", new Acte("CS", "Consultation medecin specialiste", 45.0, 80));
        ACTES.put("B", new Acte("B", "Analyse de biologie medicale", 20.0, 80));
        ACTES.put("Z", new Acte("Z", "Imagerie / radiologie", 60.0, 50));
        ACTES.put("K", new Acte("K", "Acte chirurgical / technique (lettre-cle K)", 120.0, 50));
        ACTES.put("URG", new Acte("URG", "Prise en charge aux urgences", 80.0, 80));
        ACTES.put("AMB", new Acte("AMB", "Transport sanitaire en ambulance", 100.0, 50));

        h("P001", new ActeMedical("FS-2026-0001", "2026-09-12", "CS", ACTES.get("CS").libelle(), "MED-KARRAY", 45.0, 80));
        h("P001", new ActeMedical("FS-2026-0002", "2026-10-03", "B", ACTES.get("B").libelle(), "MED-LABO", 20.0, 80));
        h("P002", new ActeMedical("FS-2026-0003", "2026-11-05", "CS", ACTES.get("CS").libelle(), "MED-MANSOUR", 45.0, 80));
        h("P004", new ActeMedical("FS-2026-0004", "2026-08-20", "C", ACTES.get("C").libelle(), "MED-BENYOUSSEF", 30.0, 80));
    }

    private static void h(String patientId, ActeMedical a) {
        HISTORIQUE.computeIfAbsent(patientId, k -> Collections.synchronizedList(new ArrayList<>())).add(a);
    }

    public static void ajouterHistorique(String patientId, ActeMedical a) {
        h(patientId, a);
    }

    private CnamData() {
    }
}
