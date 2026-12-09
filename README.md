# Smart Healthcare - Plateforme d'Hôpital Connecté et Suivi de Santé à Domicile

Projet *Service Oriented Computing* (3ème année ING GINF, 2026-2027).
4 services, 4 protocoles, un orchestrateur, une API Gateway, un client web, un Dockerfile par microservice.

## Architecture

```
                       Client web (nginx :4200)
                                │  HTTP / SSE
                         API Gateway :8888 ──────────► Eureka :8761
      ┌───────────┬───────────┼────────────┬─────────────┐
   /soap/**   /api/patients…  /graphql   /api/orchestrator/**
      │        /rendezvous…       │              │
 SOAP :8081    REST :8082    GraphQL :8083   Orchestrateur :8084
 (JAX-WS)    (Spring MVC+JPA) (Spring GraphQL)   │ │ │ │
      ▲            ▲              ▲               │ │ │ │
      └────────────┴──────────────┴───────────────┘ │ │ │   (2) SOAP, (3) REST, (4) GraphQL
                                                    │ gRPC (1) abonnement aux alertes
                              gRPC :9090 Télémétrie ◄── Capteur IoT virtuel (script)
```

| Service | Protocole | Port | Rôle |
|---|---|---|---|
| soap-service | SOAP (JAX-WS) | 8081 | `verifierDroitsCNAM`, `emettreFeuilleDeSoins`, `consulterHistorique`, `comparerGaranties` |
| rest-service | REST | 8082 | Patients, rendez-vous (CRUD), créneaux, ordonnances, urgences. OpenAPI : `/v3/api-docs`, Swagger : `/swagger-ui.html` |
| graphql-service | GraphQL | 8083 | Fiche patient consolidée, filtres service/pathologie/risque, fiches d'intervention. GraphiQL : `/graphiql` |
| telemetry-service | gRPC | 9090 | `StreamVitals` (bidirectionnel), `SubscribeAlerts` (server streaming), détection des seuils critiques |
| sensor-simulator | gRPC client | - | Capteur IoT virtuel (script) : constantes en continu + crise périodique |
| orchestrator-service | REST + clients des 4 | 8084 | Workflow d'alerte à domicile + flux SSE |
| api-gateway | HTTP | 8888 | Point d'entrée unique, routes Eureka (`lb://`) + route statique SOAP, CORS |
| discovery-service | Eureka | 8761 | Annuaire des microservices |
| client-web | - | 4200 | Interfaces patient / médecin / assurance / alertes temps réel |

## Workflow d'orchestration (Partie A)

1. Le capteur streame des constantes ; le service gRPC détecte un seuil critique et diffuse l'alerte (`SubscribeAlerts`).
2. L'orchestrateur appelle le **SOAP** : droits CNAM et taux de remboursement (acte `URG`).
3. Il appelle le **REST** : réservation d'un créneau d'urgence + envoi d'ambulance (`POST /api/urgences`).
4. Il appelle le **GraphQL** : enregistrement de l'alerte et création de la fiche d'intervention.
5. Le résultat est poussé en SSE vers l'onglet « Alertes » du client web.

Chaque étape est isolée : si l'assurance est indisponible ou si les droits sont suspendus (patient `P003`), les secours sont quand même déclenchés et l'étape est tracée en échec.

## Lancer

Prérequis : Docker Desktop (WSL2).

```powershell
docker compose up --build
```

Le premier build télécharge les dépendances Maven (plusieurs minutes). Attendre ~1 min que les services s'enregistrent dans Eureka (http://localhost:8761), puis ouvrir **http://localhost:4200**.

Sans Docker (JDK 17 + Maven 3.9) :

```powershell
mvn -DskipTests package
java -jar discovery-service/target/discovery-service-1.0.0.jar          # 1
java -cp "soap-service/target/classes;soap-service/target/lib/*" com.msd.healthcare.soap.SoapServerApp
java -cp "telemetry-service/target/classes;telemetry-service/target/lib/*" com.msd.healthcare.telemetry.TelemetryServer
java -jar rest-service/target/rest-service-1.0.0.jar
java -jar graphql-service/target/graphql-service-1.0.0.jar
java -jar orchestrator-service/target/orchestrator-service-1.0.0.jar
java -jar api-gateway/target/api-gateway-1.0.0.jar
java -cp "telemetry-service/target/classes;telemetry-service/target/lib/*" com.msd.healthcare.telemetry.SensorSimulator
```
(Sous Linux/WSL remplacer `;` par `:`. Ouvrir `client-web/index.html` dans un navigateur.)

## Tests rapides (via la Gateway)

```bash
# REST
curl http://localhost:8888/api/patients/P001
curl "http://localhost:8888/api/creneaux?medecin=Dr.%20Karray&date=$(date -d tomorrow +%F)"
# GraphQL
curl -X POST http://localhost:8888/graphql -H "Content-Type: application/json" \
  -d '{"query":"{ patientById(id:\"P001\"){ nom constantes(last:2){ spo2 } alertes{ type } traitement{ nom } } }"}'
# SOAP
curl -X POST http://localhost:8888/soap/dossier -H "Content-Type: text/xml" -d '<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:d="http://msd.tn/healthcare/dossier"><soapenv:Body><d:verifierDroitsCNAM><patientId>P001</patientId><codeActe>CS</codeActe></d:verifierDroitsCNAM></soapenv:Body></soapenv:Envelope>'
# Workflow complet sans capteur
curl -X POST http://localhost:8888/api/orchestrator/simulate-alert -H "Content-Type: application/json" -d '{"patientId":"P001","type":"CRISE_CARDIAQUE"}'
```
gRPC : le capteur et l'orchestrateur sont eux-mêmes les clients (logs : `docker compose logs -f sensor-simulator orchestrator-service`). Avec SoapUI : importer `http://localhost:8081/ws/dossier?wsdl`.

## Documentation technique (contrats)

| Protocole | Contrat | Emplacement |
|---|---|---|
| SOAP | WSDL | généré : `http://localhost:8888/soap/dossier?wsdl` |
| REST | OpenAPI | `http://localhost:8888/v3/api-docs` |
| GraphQL | SDL | `graphql-service/src/main/resources/graphql/schema.graphqls` |
| gRPC | .proto | `telemetry-proto/src/main/resources/telemetry.proto` |

`docs/export-contracts.ps1` (ou `.sh`) copie les quatre contrats dans `docs/contracts/` quand la plateforme tourne.

## Structure

```
telemetry-proto/        contrat .proto partagé + code généré (protoc-jar-maven-plugin)
telemetry-service/      serveur gRPC + SensorSimulator
soap-service/           JAX-WS (POJO annoté, WSDL généré)
rest-service/           Spring Boot, JPA/H2, springdoc
graphql-service/        Spring for GraphQL
orchestrator-service/   workflow + client SOAP/REST/GraphQL/gRPC + SSE
api-gateway/            Spring Cloud Gateway
discovery-service/      Eureka
client-web/             HTML/JS statique servi par nginx
docker-compose.yml
```

## Limites et pistes

- Données en mémoire (H2 / listes) : à remplacer par une base par microservice (cf. chapitre 8).
- Pas d'authentification : ajouter JWT à la Gateway, WS-Security côté SOAP.
- Tarifs et taux CNAM illustratifs (80 % / 50 %).
- Client en JS pur : portable vers Angular (les appels `api()`, `gql()`, `soap()` se transposent en services HttpClient).
- WSDL : l'adresse `soap:address` affiche l'hôte interne du conteneur ; dans SoapUI, surcharger l'endpoint par `http://localhost:8888/soap/dossier`.
- Pistes : Config Server, broker Kafka/RabbitMQ pour les alertes, déploiement Kubernetes (Deployment + Service NodePort).
