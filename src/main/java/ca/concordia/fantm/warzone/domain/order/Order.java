package ca.concordia.fantm.warzone.domain.order;

import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import java.util.List;

/**
 * Represents a game order.
 *
 * <p>Implementations of this interface define the behavior and details of a game order
 */
public interface Order {

  /**
   * Provides a brief summary of the order.
   *
   * @return a string summarizing the details of the order.
   */
  String getSummary();

  /**
   * Executes the order and returns a message representing the outcome.
   *
   * @return a message code indicating the result
   * @throws OrderException if an error occurs during execution
   */
  List<String> execute() throws OrderException;
}
