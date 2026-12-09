package com.msd.healthcare.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

@XmlAccessorType(XmlAccessType.FIELD)
public class ComparaisonGaranties {
    public String patientId;
    public String acteA;
    public String acteB;
    public int tauxA;
    public int tauxB;
    public double remboursementA;
    public double remboursementB;
    public int differenceTaux;
    public String meilleureCouverture;
}
