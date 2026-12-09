package com.msd.healthcare.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

@XmlAccessorType(XmlAccessType.FIELD)
public class ActeMedical {
    public String numeroFeuille;
    public String date;
    public String codeActe;
    public String libelleActe;
    public String medecinId;
    public double montant;
    public int tauxRemboursement;

    public ActeMedical() {
    }

    public ActeMedical(String numeroFeuille, String date, String codeActe, String libelleActe,
                       String medecinId, double montant, int tauxRemboursement) {
        this.numeroFeuille = numeroFeuille;
        this.date = date;
        this.codeActe = codeActe;
        this.libelleActe = libelleActe;
        this.medecinId = medecinId;
        this.montant = montant;
        this.tauxRemboursement = tauxRemboursement;
    }
}
