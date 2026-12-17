# Testspezifikation Game Gallery

Die Testfälle stammen aus unseren User Stories. Die Spalte Ist füllen wir erst nach dem Testen aus.

## Funktionale Tests

| Nr. | Vorgehen | Soll | Ist |
|---|---|---|---|
| F1 | Ohne Login ein Spiel erstellen | 401 | |
| F2 | Als USER ein eigenes Spiel mit Bewertung erstellen | 201; Spiel und Bewertung sind gespeichert | |
| F3 | Beim Erstellen ist die Bewertung fehlerhaft | Weder Spiel noch Bewertung werden gespeichert | |
| F4 | Als USER die eigenen Spiele anzeigen | Nur eigene Spiele sind sichtbar | |
| F5 | Als USER ein fremdes Spiel bearbeiten | 403 oder 404; Spiel bleibt unverändert | |
| F6 | Dasselbe Spiel in zwei Fenstern ändern | Erste Änderung erfolgreich, zweite erhält 409 | |
| F7 | Als USER die Benutzerverwaltung aufrufen | 403 | |
| F8 | Als ADMIN Benutzer und deren Spiele verwalten | Erstellen, Anzeigen, Bearbeiten und Löschen funktionieren | |
| F9 | Zwei ADMINs bearbeiten denselben Benutzer | Erste Änderung erfolgreich, zweite erhält 409 | |
| F10 | Im Frontend mit gültigen Daten anmelden | Login funktioniert und die eigene Sammlung öffnet sich | |
| F11 | Ohne Login die persönliche Sammlung öffnen | Die Login-Seite wird angezeigt | |

## Nicht funktionaler Test

| Nr. | Vorgehen | Soll | Ist |
|---|---|---|---|
| N1 | Gespeichertes Passwort in PostgreSQL prüfen | Passwort steht als BCrypt-Hash in der Datenbank, nicht im Klartext | |

*Rechtschreibung sowie Grammatik mit KI überarbeitet - Rein textlich*