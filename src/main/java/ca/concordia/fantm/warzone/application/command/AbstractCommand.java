package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.state.GameState;
import java.util.List;

/**
 * Represents an abstract command that can be executed in the Warzone game. Each command has a name,
 * a list of parameters, and a list of options.
 */
public abstract class AbstractCommand {

  /** The name of the command. */
  protected String d_commandName;

  /** The list of parameters associated with the command. */
  protected List<String> d_parameters;

  /** The list of options associated with the command. */
  protected List<Option> d_options;

  /**
   * Constructs a new command with the specified name, parameters, and options.
   *
   * @param p_commandName the name of the command
   * @param p_parameters the list of parameters
   * @param p_options the list of options
   * @throws IllegalArgumentException if the command name, parameters, or options are invalid
   */
  public AbstractCommand(String p_commandName, List<String> p_parameters, List<Option> p_options)
      throws IllegalArgumentException {
    validateCommandName(p_commandName);
    validateParameters(p_parameters);
    validateOptions(p_options);
    this.d_commandName = p_commandName;
    this.d_parameters = p_parameters;
    this.d_options = p_options;
  }

  /**
   * Validates the command name.
   *
   * @param p_commandName the command name to validate
   * @throws IllegalArgumentException if the command name is invalid
   */
  protected abstract void validateCommandName(String p_commandName) throws IllegalArgumentException;

  /**
   * Validates the parameters of the command.
   *
   * @param p_parameters the parameters to validate
   * @throws IllegalArgumentException if the parameters are invalid
   */
  protected abstract void validateParameters(List<String> p_parameters)
      throws IllegalArgumentException;

  /**
   * Validates the options of the command.
   *
   * @param p_options the options to validate
   * @throws IllegalArgumentException if the options are invalid
   */
  protected abstract void validateOptions(List<Option> p_options) throws IllegalArgumentException;

  /**
   * Returns a string representation of the command.
   *
   * @return a string representation of the command
   */
  @Override
  public String toString() {
    return "Command{"
        + "commandName='"
        + d_commandName
        + '\''
        + ",\n parameters="
        + d_parameters
        + ",\n options="
        + d_options
        + '}';
  }

  /**
   * Executes the command, modifying the given game state accordingly.
   *
   * @param p_currentState the current game state
   * @return the new game state after executing the command
   */
  public abstract GameState execute(GameState p_currentState);
}
