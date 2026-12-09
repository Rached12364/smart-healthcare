package com.msd.healthcare.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

@XmlAccessorType(XmlAccessType.FIELD)
public class DroitsCNAM {
    public String patientId;
    public String nomComplet;
    public String numeroCnam;
    public String regime;
    public boolean droitOuvert;
    public String codeActe;
    public String libelleActe;
    public int tauxRemboursement;      // 80 ou 50 (%)
    public double tarifReference;      // TND
    public double montantPrisEnCharge; // TND
    public String message;
    public String dateVerification;
}
