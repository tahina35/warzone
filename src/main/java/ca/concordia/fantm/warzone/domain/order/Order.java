package ca.concordia.fantm.warzone.domain.order;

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
}
