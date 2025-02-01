package ca.concordia.fantm.warzone.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Provides services to parse and execute commands within the game.
 *
 * <p>This service maintains a history of executed commands and allows parsing of raw command
 * strings into {@code Command} objects.
 */
public class CommandService {
  private final List<Command> d_commandHistory = new ArrayList<>();

  /** Constructs a new {@code CommandService} instance. */
  public CommandService() {}

  /**
   * Parses a command string into a {@code Command} object.
   *
   * @param p_command the raw command string
   * @return a {@code Command} object representing the parsed command
   * @throws InvalidCommandException if the command format is invalid
   */
  public Command parseCommand(String p_command) throws InvalidCommandException {
    return new Command(p_command);
  }

  /**
   * Executes a given command and adds it to the command history.
   *
   * @param p_command the command to execute
   */
  public void execute(Command p_command) {
    this.d_commandHistory.add(p_command);
  }

  /**
   * Retrieves an unmodifiable list of previously executed commands.
   *
   * @return a list of executed commands
   */
  public List<Command> getCommandHistory() {
    return Collections.unmodifiableList(d_commandHistory);
  }
}
