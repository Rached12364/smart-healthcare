#!/usr/bin/env bash
# A lancer quand la plateforme tourne (docker compose up). Produit la documentation technique du sujet.
set -e
mkdir -p docs/contracts
curl -sf "http://localhost:8888/soap/dossier?wsdl"  -o docs/contracts/dossier-patient.wsdl
curl -sf "http://localhost:8888/soap/dossier?xsd=1" -o docs/contracts/dossier-patient.xsd || true
curl -sf "http://localhost:8888/v3/api-docs"        -o docs/contracts/portail-patient.openapi.json
cp graphql-service/src/main/resources/graphql/schema.graphqls docs/contracts/dashboard.graphqls
cp telemetry-proto/src/main/resources/telemetry.proto         docs/contracts/telemetry.proto
echo "Contrats exportes dans docs/contracts"
