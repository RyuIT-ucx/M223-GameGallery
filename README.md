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

## Admin-Login

Beim Start legt das Backend einen Admin an, falls es ihn noch nicht gibt:

- Name: `admin`
- Passwort: `Admin1234!`

Mit den Umgebungsvariablen `ADMIN_USERNAME` und `ADMIN_PASSWORD` kann man andere Werte setzen.
Spiele ohne Besitzer aus der alten Datenbank werden dem Admin zugeteilt.

## API

| Methode | Pfad | Wer | Zweck |
|---|---|---|---|
| POST | `/api/auth/register` | alle | Registrieren |
| POST | `/api/auth/login` | alle | Login, gibt Token zurück |
| GET | `/api/games` | angemeldet | Eigene Spiele |
| GET | `/api/games/{id}` | angemeldet | Ein eigenes Spiel |
| POST | `/api/games` | angemeldet | Eigenes Spiel mit Bewertung erstellen |
| PUT | `/api/games/{id}` | angemeldet | Eigenes Spiel ändern (mit `version`) |
| DELETE | `/api/games/{id}` | angemeldet | Eigenes Spiel löschen |
| GET, POST | `/api/admin/users` | ADMIN | Benutzer anzeigen, erstellen |
| GET, PUT, DELETE | `/api/admin/users/{userId}` | ADMIN | Benutzer anzeigen, ändern (mit `version`), löschen |
| GET, POST | `/api/admin/users/{userId}/games` | ADMIN | Spiele eines Benutzers anzeigen, erstellen |
| GET, PUT, DELETE | `/api/admin/users/{userId}/games/{gameId}` | ADMIN | Spiel eines Benutzers anzeigen, ändern, löschen |

Fremde Spiele geben 404 zurück. Wer mit einer veralteten `version` speichert, bekommt 409.

## Tests

Im Order "backend": ".\mvnw.cmd test"
Im Ordner "frontend": "npm test"
