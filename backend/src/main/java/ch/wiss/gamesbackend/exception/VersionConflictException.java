package ch.wiss.gamesbackend.exception;

public class VersionConflictException extends RuntimeException {

    public VersionConflictException() {
        super("Die Daten wurden inzwischen geändert. Bitte lade den aktuellen Stand neu.");
    }
}
