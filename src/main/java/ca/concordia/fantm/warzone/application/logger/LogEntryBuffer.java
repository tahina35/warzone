package ca.concordia.fantm.warzone.application.logger;

import java.util.ArrayList;
import java.util.List;

public class LogEntryBuffer {

    /** Singleton instance of the LogEntryBuffer. */
    private static final LogEntryBuffer INSTANCE = new LogEntryBuffer();

    private final List<LogObserver> observers = new ArrayList<>();

    private LogEntryBuffer() {}

    /**
     * Retrieves the singleton instance of LogEntryBuffer.
     *
     * @return the singleton instance of LogEntryBuffer
     */
    public static LogEntryBuffer getInstance() {
        return INSTANCE;
    }

    // Register an observer
    public void addObserver(LogObserver observer) {
        observers.add(observer);
    }

    // Unregister an observer
    public void removeObserver(LogObserver observer) {
        observers.remove(observer);
    }

    // Notify all observers
    private void notifyObservers(List<String> messages) {
        for (LogObserver observer : observers) {
            observer.update(messages);
        }
    }

    // Log a message and notify observers
    public void log(List<String> messages) {
        notifyObservers(messages);
    }
}
