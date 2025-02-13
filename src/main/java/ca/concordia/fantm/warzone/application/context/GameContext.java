package ca.concordia.fantm.warzone.application.context;

import ca.concordia.fantm.warzone.application.command.InvalidCommandException;
import ca.concordia.fantm.warzone.domain.Player;

import java.util.*;

/**
 * Singleton class representing the game context. This class manages global game
 * state throughout
 * the game session.
 */
public class GameContext {

  /** Singleton instance of the GameContext. */
  private static final GameContext INSTANCE = new GameContext();

  /**
   * Retrieves the singleton instance of GameContext.
   *
   * @return the singleton instance of GameContext
   */
  public static GameContext getInstance() {
    return INSTANCE;
  }

  /** Private constructor to prevent external instantiation. */
  private GameContext() {
    super();
  }

  /** List to store messages. */
  private final List<String> d_messages = new ArrayList<>();

  /** List to store error messages. */
  private final List<String> d_errors = new ArrayList<>();

  /**
   * Adds a message to the message list.
   *
   * @param p_message the message to add
   */
  public void addMessage(String p_message) {
    d_messages.add(p_message);
  }

  /**
   * Retrieves and clears all stored messages.
   *
   * @return a list of messages that were stored
   */
  public List<String> consumeMessages() {
    List<String> messages = new ArrayList<>(this.d_messages);
    this.d_messages.clear();
    return messages;
  }

  /**
   * Adds an error message to the error list.
   *
   * @param p_error the error message to add
   */
  public void addError(String p_error) {
    d_errors.add(p_error);
  }

  /**
   * Retrieves and clears all stored error messages.
   *
   * @return a list of error messages that were stored
   */
  public List<String> consumeErrors() {
    List<String> errors = new ArrayList<>(this.d_errors);
    this.d_errors.clear();
    return errors;
  }



}
