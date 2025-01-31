package ca.concordia.fantm.warzone.domain;

public class InvalidCommandException extends Exception {

    public InvalidCommandException(String message) {
        super(message);
    }
}
