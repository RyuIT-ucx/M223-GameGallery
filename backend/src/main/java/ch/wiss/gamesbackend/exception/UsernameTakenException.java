package ch.wiss.gamesbackend.exception;

public class UsernameTakenException extends RuntimeException {

    public UsernameTakenException(String username) {
        super("Der Name " + username + " ist schon vergeben.");
    }
}
