package ca.concordia.fantm.warzone.application.logger;

import java.util.List;

/** Interface for log observers. */
public interface LogObserver {

  /**
   * Updates the observer with new log messages.
   *
   * @param p_messages The list of log messages.
   */
  void update(List<String> p_messages);
}
