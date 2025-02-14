package ca.concordia.fantm.warzone.domain.exceptions;

public class DomainLayerException extends Exception {

    /**
     * Constructs a DomainLayerException with the specified detail message.
     *
     * @param p_message the detail message explaining the cause of the exception
     */
    public DomainLayerException(String p_message) {
        super(p_message);
    }
}