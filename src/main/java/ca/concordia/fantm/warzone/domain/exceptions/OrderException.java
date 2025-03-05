package ca.concordia.fantm.warzone.domain.exceptions;

/**
 * Exception thrown to indicate an error related to order operations.
 *
 * <p>This exception is used within the Warzone domain to signal issues when processing or executing
 * orders. Since it extends {@link Exception}, it is a checked exception and must be declared in a
 * method or constructor's {@code throws} clause if it can be thrown by the execution of the method
 * or constructor and propagate outside the method or constructor boundary.
 */
public class OrderException extends Exception {

  /**
   * Constructs a new OrderException with the specified detail message.
   *
   * @param p_message the detail message that explains the reason for the exception.
   */
  public OrderException(String p_message) {
    super(p_message);
  }
}
