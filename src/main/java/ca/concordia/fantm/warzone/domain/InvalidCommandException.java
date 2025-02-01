package ca.concordia.fantm.warzone.domain;

public class InvalidCommandException extends Exception {

    public InvalidCommandException(String p_message) {
        super(p_message);
    }
}
