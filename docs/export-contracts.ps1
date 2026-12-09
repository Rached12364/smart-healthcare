# PowerShell : lancer depuis la racine du projet, plateforme demarree
New-Item -ItemType Directory -Force docs\contracts | Out-Null
Invoke-WebRequest "http://localhost:8888/soap/dossier?wsdl"  -OutFile docs\contracts\dossier-patient.wsdl
try { Invoke-WebRequest "http://localhost:8888/soap/dossier?xsd=1" -OutFile docs\contracts\dossier-patient.xsd } catch {}
Invoke-WebRequest "http://localhost:8888/v3/api-docs"        -OutFile docs\contracts\portail-patient.openapi.json
Copy-Item graphql-service\src\main\resources\graphql\schema.graphqls docs\contracts\dashboard.graphqls
Copy-Item telemetry-proto\src\main\resources\telemetry.proto         docs\contracts\telemetry.proto
Write-Host "Contrats exportes dans docs\contracts"
