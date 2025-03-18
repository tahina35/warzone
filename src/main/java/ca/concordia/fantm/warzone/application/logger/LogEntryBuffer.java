package ca.concordia.fantm.warzone.application.logger;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** A class to log the effect of all game actions including commands and orders. */
public class LogEntryBuffer {

  /** Singleton instance of the LogEntryBuffer. */
  private static final LogEntryBuffer INSTANCE = new LogEntryBuffer();

  /** List of observers that will be notified when a new log entry is added. */
  private final List<LogObserver> observers = new ArrayList<>();

  /** The maximum number of log entries to store. */
  private final int d_bufferCapacity = 15;

  /** The buffer of log entries. */
  private final List<String> d_buffer = new ArrayList<>();

  static {
    // Register JVM shutdown hook
    Runtime.getRuntime()
        .addShutdownHook(
            new Thread(
                () -> {
                  getInstance().log(System.lineSeparator());
                  getInstance().log("====== Game terminated ======");
                  getInstance().flush();
                }));
  }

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
   * Notifies all observers with a message.
   *
   * @param message the message to notify observers with
   */
  private void notifyObservers(String message) {
    for (LogObserver observer : observers) {
      observer.update(message);
    }
  }

  /**
   * Log messages and notify observers
   *
   * @param p_message the list of messages to log
   */
  public void log(String p_message) {
    String l_timestamp =
        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));

    if (p_message.equals(System.lineSeparator())) {
      d_buffer.add(""); // line break
    } else {
      d_buffer.add(String.format("[%s] %s", l_timestamp, p_message));
    }

    if (d_buffer.size() == d_bufferCapacity) {
      flush();
    }
  }

  /**
   * Log messages and notify observers. Adds the current phase of the game to the log message.
   *
   * @param p_message the list of messages to log
   * @param p_currentPhase the current phase of the game
   */
  public void log(String p_message, String p_currentPhase) {
    String l_timestamp =
        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));

    d_buffer.add(String.format("[%s] [%s Phase] %s", l_timestamp, p_currentPhase, p_message));

    if (d_buffer.size() == d_bufferCapacity) {
      flush();
    }
  }

  /** Flushes the buffer and notifies observers. */
  public void flush() {
    String l_logEntry = String.join("\n", d_buffer);
    notifyObservers(l_logEntry);
    d_buffer.clear();
  }
}
