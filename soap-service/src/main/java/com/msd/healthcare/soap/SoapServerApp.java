package com.msd.healthcare.soap;

import jakarta.xml.ws.Endpoint;

/** Publie le service SOAP : WSDL sur http://host:8081/ws/dossier?wsdl */
public class SoapServerApp {
    public static void main(String[] args) throws Exception {
        String url = System.getenv().getOrDefault("SOAP_URL", "http://0.0.0.0:8081/ws/dossier");
        Endpoint.publish(url, new DossierPatientService());
        System.out.println("[soap] DossierPatientService publie sur " + url + " (WSDL: ?wsdl)");
        Thread.currentThread().join();
    }
}
