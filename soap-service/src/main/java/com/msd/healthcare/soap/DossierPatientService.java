package com.msd.healthcare.soap;

import com.msd.healthcare.soap.data.CnamData;
import com.msd.healthcare.soap.data.CnamData.Acte;
import com.msd.healthcare.soap.data.CnamData.Assure;
import com.msd.healthcare.soap.model.ActeMedical;
import com.msd.healthcare.soap.model.ComparaisonGaranties;
import com.msd.healthcare.soap.model.DroitsCNAM;
import com.msd.healthcare.soap.model.FeuilleDeSoins;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Service 1 - Dossier patient informatise & facturation assurance (SOAP).
 * Approche bottom-up (POJO annote) : le WSDL est genere a l'adresse ?wsdl.
 */
@WebService(serviceName = "DossierPatientService",
        portName = "DossierPatientPort",
        targetNamespace = "http://msd.tn/healthcare/dossier")
public class DossierPatientService {

    private static final AtomicInteger SEQ = new AtomicInteger(100);

    @WebMethod(operationName = "verifierDroitsCNAM")
    @WebResult(name = "droits")
    public DroitsCNAM verifierDroitsCNAM(@WebParam(name = "patientId") String patientId,
                                         @WebParam(name = "codeActe") String codeActe) {
        Assure a = assure(patientId);
        Acte acte = acte(codeActe);

        DroitsCNAM d = new DroitsCNAM();
        d.patientId = a.patientId();
        d.nomComplet = a.nomComplet();
        d.numeroCnam = a.numeroCnam();
        d.regime = a.regime();
        d.droitOuvert = a.droitsOuverts();
        d.codeActe = acte.code();
        d.libelleActe = acte.libelle();
        d.tarifReference = acte.tarif();
        d.dateVerification = LocalDateTime.now().toString();
        if (a.droitsOuverts()) {
            d.tauxRemboursement = acte.taux();
            d.montantPrisEnCharge = round(acte.tarif() * acte.taux() / 100.0);
            d.message = "Droits ouverts : prise en charge a " + acte.taux() + " %";
        } else {
            d.tauxRemboursement = 0;
            d.montantPrisEnCharge = 0;
            d.message = a.motifSuspension();
        }
        return d;
    }

    @WebMethod(operationName = "emettreFeuilleDeSoins")
    @WebResult(name = "feuille")
    public FeuilleDeSoins emettreFeuilleDeSoins(@WebParam(name = "patientId") String patientId,
                                                @WebParam(name = "codeActe") String codeActe,
                                                @WebParam(name = "medecinId") String medecinId) {
        Assure a = assure(patientId);
        Acte acte = acte(codeActe);
        if (!a.droitsOuverts()) {
            throw new IllegalStateException("Emission impossible : " + a.motifSuspension());
        }
        FeuilleDeSoins f = new FeuilleDeSoins();
        f.numero = "FS-" + LocalDate.now().getYear() + "-" + String.format("%04d", SEQ.incrementAndGet());
        f.patientId = a.patientId();
        f.numeroCnam = a.numeroCnam();
        f.medecinId = medecinId == null || medecinId.isBlank() ? "MED-INCONNU" : medecinId;
        f.codeActe = acte.code();
        f.libelleActe = acte.libelle();
        f.tarif = acte.tarif();
        f.tauxRemboursement = acte.taux();
        f.montantRembourse = round(acte.tarif() * acte.taux() / 100.0);
        f.resteACharge = round(acte.tarif() - f.montantRembourse);
        f.dateEmission = LocalDateTime.now().toString();
        f.statut = "CERTIFIEE";
        f.signatureCertifiee = sha256(f.numero + f.patientId + f.numeroCnam + f.codeActe + f.tarif + f.dateEmission);

        CnamData.ajouterHistorique(a.patientId(), new ActeMedical(f.numero, LocalDate.now().toString(),
                acte.code(), acte.libelle(), f.medecinId, acte.tarif(), acte.taux()));
        return f;
    }

    @WebMethod(operationName = "consulterHistorique")
    @WebResult(name = "acte")
    public List<ActeMedical> consulterHistorique(@WebParam(name = "patientId") String patientId) {
        assure(patientId);
        List<ActeMedical> h = CnamData.HISTORIQUE.get(patientId);
        if (h == null) {
            return new ArrayList<>();
        }
        synchronized (h) {
            return new ArrayList<>(h);
        }
    }

    @WebMethod(operationName = "comparerGaranties")
    @WebResult(name = "comparaison")
    public ComparaisonGaranties comparerGaranties(@WebParam(name = "patientId") String patientId,
                                                  @WebParam(name = "codeActeA") String codeActeA,
                                                  @WebParam(name = "codeActeB") String codeActeB) {
        assure(patientId);
        Acte a = acte(codeActeA);
        Acte b = acte(codeActeB);
        ComparaisonGaranties c = new ComparaisonGaranties();
        c.patientId = patientId;
        c.acteA = a.code();
        c.acteB = b.code();
        c.tauxA = a.taux();
        c.tauxB = b.taux();
        c.remboursementA = round(a.tarif() * a.taux() / 100.0);
        c.remboursementB = round(b.tarif() * b.taux() / 100.0);
        c.differenceTaux = Math.abs(a.taux() - b.taux());
        c.meilleureCouverture = a.taux() == b.taux() ? "EGALE" : (a.taux() > b.taux() ? a.code() : b.code());
        return c;
    }

    // ---------- utilitaires ----------
    private Assure assure(String patientId) {
        Assure a = patientId == null ? null : CnamData.ASSURES.get(patientId.trim());
        if (a == null) {
            throw new IllegalArgumentException("Patient inconnu : " + patientId);
        }
        return a;
    }

    private Acte acte(String code) {
        Acte a = code == null ? null : CnamData.ACTES.get(code.trim().toUpperCase());
        if (a == null) {
            throw new IllegalArgumentException("Code acte inconnu : " + code + " (valeurs : " + CnamData.ACTES.keySet() + ")");
        }
        return a;
    }

    private static double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private static String sha256(String s) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
