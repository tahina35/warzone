package ca.concordia.fantm.warzone.application.logger;

/** Interface for log observers. */
public interface LogObserver {

  /**
   * Notifies the observer with a message
   *
   * @param p_message the message to notify the observer with
   */
  void update(String p_message);
}
