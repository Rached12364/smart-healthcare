package com.msd.healthcare.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

@XmlAccessorType(XmlAccessType.FIELD)
public class FeuilleDeSoins {
    public String numero;
    public String patientId;
    public String numeroCnam;
    public String medecinId;
    public String codeActe;
    public String libelleActe;
    public double tarif;
    public int tauxRemboursement;
    public double montantRembourse;
    public double resteACharge;
    public String dateEmission;
    public String signatureCertifiee; // SHA-256 du contenu
    public String statut;
}
