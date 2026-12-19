package ch.wiss.gamesbackend.exception;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(Long id) {
        super("Kein Benutzer mit der id " + id + " gefunden!");
    }
}
