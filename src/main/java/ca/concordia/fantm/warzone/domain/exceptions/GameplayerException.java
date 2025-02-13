package ca.concordia.fantm.warzone.domain.exceptions;

public class GameplayerException extends Exception {

    /**
     * Constructs an DomainLayerException with the specified detail message.
     *
     * @param p_message the detail message explaining the cause of the exception
     */
    public GameplayerException(String p_message) {
        super(p_message);
    }
}