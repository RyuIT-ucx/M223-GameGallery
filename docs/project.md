# Projekt: Game Gallery

## Idee
Unsere Game Gallery verwaltet Spiele und Bewertungen. Neu können sich Benutzer anmelden und ihre persönliche Spielesammlung führen.
Administratoren können Benutzer und deren Spiele verwalten.

## Rollen
| Rolle | Darf | Darf nicht |
|---|---|---|
| USER | Eigene Spiele und Bewertungen sehen und verwalten | Daten anderer Benutzer sehen oder ändern |
| ADMIN | Benutzer und deren Spiele sehen und verwalten | — |

## Was gehört wem?
Ein Spiel gehört genau einem Benutzer. Eine Bewertung gehört zum Spiel.
Der Besitzer wird aus dem Login-Token bestimmt, nicht aus einer eingegebenen Benutzer-ID.

## Wenn zwei gleichzeitig schreiben
Zwei Fenster bearbeiten dasselbe Spiel: Die erste Änderung wird gespeichert.
Das zweite Fenster erhält 409 und muss den aktuellen Stand neu laden.
Dasselbe wird geprüft, wenn zwei Admins denselben Benutzer bearbeiten.

## Was zusammengehört
Ein neues Spiel und seine erste Bewertung werden gemeinsam gespeichert.
Schlägt die Bewertung fehl, bleibt auch das Spiel nicht gespeichert.

## User Stories

### Story 1: Eigenes Spiel erfassen
Als USER möchte ich ein Spiel mit Bewertung speichern, damit ich meine Sammlung führen kann.

Kriterien: angemeldet → 201; ohne Login → 401; Fehler beim Speichern der Bewertung → kein halbes Spiel in der Datenbank.

### Story 2: Eigenes Spiel bearbeiten
Als USER möchte ich mein Spiel ändern, damit meine Sammlung aktuell bleibt.

Kriterien: eigenes Spiel → 200; fremdes Spiel → 403 oder 404; veraltete Version aus einem zweiten Fenster → 409.

### Story 3: Benutzer verwalten
Als ADMIN möchte ich Benutzer und ihre Spiele verwalten, damit ich die App betreuen kann.

Folgende Kriterien für den Admin:
- Ein ADMIN kann die Benutzerliste sehen sowie Benutzer erstellen, ändern und löschen.
- Ein ADMIN kann die Spiele eines Benutzers sehen, erstellen, ändern und löschen.
- Ein USER kann diese Verwaltungsfunktionen nicht aufrufen und erhält 403.
- Ändern zwei ADMINs denselben Benutzer auf Basis der gleichen Version,
  gelingt die erste Änderung; die zweite erhält 409.



*Grammatik und Rechtschreibung mit KI überarbeitet*