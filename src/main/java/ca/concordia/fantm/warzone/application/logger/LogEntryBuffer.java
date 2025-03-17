package ca.concordia.fantm.warzone.application.logger;

import java.util.ArrayList;
import java.util.List;

/** A class to log the effect of all game actions including commands and orders. */
public class LogEntryBuffer {

  /** Singleton instance of the LogEntryBuffer. */
  private static final LogEntryBuffer INSTANCE = new LogEntryBuffer();

  /** List of observers that will be notified when a new log entry is added. */
  private final List<LogObserver> observers = new ArrayList<>();

  /** Private constructor to enforce singleton pattern. */
  private LogEntryBuffer() {}

  /**
   * Retrieves the singleton instance of LogEntryBuffer.
   *
   * @return the singleton instance of LogEntryBuffer
   */
  public static LogEntryBuffer getInstance() {
    return INSTANCE;
  }

  /**
   * Adds an observer to the list of observers.
   *
   * @param observer the observer to add
   */
  public void addObserver(LogObserver observer) {
    observers.add(observer);
  }

  /**
   * Removes an observer from the list of observers.
   *
   * @param observer the observer to remove
   */
  public void removeObserver(LogObserver observer) {
    observers.remove(observer);
  }

  /**
   * Notifies all observers with a list of messages.
   *
   * @param messages the list of messages to notify observers with
   */
  private void notifyObservers(List<String> messages) {
    for (LogObserver observer : observers) {
      observer.update(messages);
    }
  }

  /**
   * Log messages and notify observers
   *
   * @param messages the list of messages to log
   */
  public void log(List<String> messages) {
    notifyObservers(messages);
  }
}
