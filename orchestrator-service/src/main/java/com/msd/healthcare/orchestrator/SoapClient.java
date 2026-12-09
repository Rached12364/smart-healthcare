package com.msd.healthcare.orchestrator;

import com.msd.healthcare.orchestrator.Dto.DroitsResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;

/** Client SOAP leger : enveloppe construite a la main, reponse analysee en DOM (pas de stubs wsimport). */
@Component
public class SoapClient {

    private static final String NS = "http://msd.tn/healthcare/dossier";
    private final RestClient http = RestClient.create();
    private final String url;

    public SoapClient(@Value("${services.soap-url}") String url) {
        this.url = url;
    }

    public DroitsResult verifierDroits(String patientId, String codeActe) throws Exception {
        String envelope = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:d=\"" + NS + "\">"
                + "<soapenv:Body><d:verifierDroitsCNAM>"
                + "<patientId>" + escape(patientId) + "</patientId>"
                + "<codeActe>" + escape(codeActe) + "</codeActe>"
                + "</d:verifierDroitsCNAM></soapenv:Body></soapenv:Envelope>";

        String xml = http.post().uri(url)
                .contentType(MediaType.TEXT_XML)
                .header("SOAPAction", "\"\"")
                .body(envelope)
                .retrieve()
                .body(String.class);

        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
        f.setNamespaceAware(true);
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        Document doc = f.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));

        String taux = text(doc, "tauxRemboursement");
        return new DroitsResult(
                "true".equals(text(doc, "droitOuvert")),
                taux == null ? 0 : Integer.parseInt(taux.trim()),
                text(doc, "regime"), text(doc, "message"), text(doc, "nomComplet"));
    }

    private static String text(Document d, String local) {
        NodeList nl = d.getElementsByTagNameNS("*", local);
        if (nl.getLength() == 0) {
            nl = d.getElementsByTagName(local);
        }
        return nl.getLength() == 0 ? null : nl.item(0).getTextContent();
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
