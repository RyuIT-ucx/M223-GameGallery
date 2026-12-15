# M223 Game Gallery 

In diesem Repo erweitern wir unser vorgängiges Projekt von Modul 294 zu einem Multi-User-App.

Ausgangsprojekt: https://github.com/gabi0dev/M294


## Voraussetzungen

- Java 21 oder neuer
- Node.js und npm
- Docker Desktop

## Starten

1. Im Hauptorder die Datenbank starten:

powershell:
docker compose up -d

2. Das Backend in einem seperaten Terminal gleichzeitig starten:

powershell:
cd backend, 
.\mvnw.cmd spring-boot:run

3. In einem dritten Terminal das Frontend starten:

powershell:
cd frontend,
npm ci,
npm run dev

Danach ist die App unter http://localhost:5173 zu finden.

## Tests

Im Order "backend": ".\mvnw.cmd test"
Im Ordner "frontend": "npm test"
