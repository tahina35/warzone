package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.application.state.ShutdownState;
import java.util.List;

/**
 * Represents the 'quit' command, which terminates the game by transitioning to the {@link
 * ShutdownState}.
 */
public class QuitCommand extends AbstractCommand {

  /**
   * Constructs a {@code QuitCommand} instance.
   *
   * @param p_commandName the name of the command, expected to be "quit"
   * @param p_parameters the parameters for the command (should be empty)
   * @param p_options the options for the command (should be empty)
   * @throws IllegalArgumentException if the command name is invalid or if parameters/options are
   *     provided
   */
  public QuitCommand(String p_commandName, List<String> p_parameters, List<Option> p_options)
      throws IllegalArgumentException {
    super(p_commandName, p_parameters, p_options);
  }

  /**
   * Validates the command name, ensuring it is "quit".
   *
   * @param p_commandName the command name to validate
   * @throws IllegalArgumentException if the command name is not "quit"
   */
  @Override
  protected void validateCommandName(String p_commandName) throws IllegalArgumentException {
    if (!"quit".equals(p_commandName)) {
      throw new IllegalArgumentException(
          "Invalid command name: '" + p_commandName + "'. Expected command name is 'quit'.");
    }
  }

  /**
   * Ensures that no parameters are provided for the "quit" command.
   *
   * @param p_parameters the list of parameters to validate
   * @throws IllegalArgumentException if any parameters are provided
   */
  @Override
  protected void validateParameters(List<String> p_parameters) throws IllegalArgumentException {
    if (p_parameters != null && !p_parameters.isEmpty()) {
      throw new IllegalArgumentException(
          "The 'quit' command does not accept parameters. Provided parameters: " + p_parameters);
    }
  }

  /**
   * Ensures that no options are provided for the "quit" command.
   *
   * @param p_options the list of options to validate
   * @throws IllegalArgumentException if any options are provided
   */
  @Override
  protected void validateOptions(List<Option> p_options) throws IllegalArgumentException {
    if (p_options != null && !p_options.isEmpty()) {
      throw new IllegalArgumentException(
          "The 'quit' command does not accept options. Provided options: " + p_options);
    }
  }

  /**
   * Executes the "quit" command, transitioning the game to the {@link ShutdownState}.
   *
   * @param p_currentState the current game state
   * @return a new {@link ShutdownState} instance, indicating that the game is terminating
   */
  @Override
  public GameState execute(GameState p_currentState) {
    return new ShutdownState();
  }
}
