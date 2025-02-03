package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.state.GameContext;
import ca.concordia.fantm.warzone.application.state.GameState;
import java.util.List;

/**
 * Example command class for demonstration purposes. This command validates the command name,
 * parameters, and options before execution.
 */
public class ExampleCommand extends AbstractCommand {

  private final GameContext d_gameContext;

  /**
   * Constructs a ExampleCommand with the specified command name, parameters, and options.
   *
   * @param commandName the name of the command
   * @param parameters the list of parameters
   * @param options the list of options
   * @throws IllegalArgumentException if the command name or parameters are invalid
   */
  public ExampleCommand(String commandName, List<String> parameters, List<Option> options)
      throws IllegalArgumentException {
    this(commandName, parameters, options, GameContext.getInstance());
  }

  /**
   * Constructs a ExampleCommand with the specified command name, parameters, options, and game
   * context.
   *
   * @param commandName the name of the command
   * @param parameters the list of parameters
   * @param options the list of options
   * @param p_gameContext the game context instance
   * @throws IllegalArgumentException if the command name or parameters are invalid
   */
  public ExampleCommand(
      String commandName, List<String> parameters, List<Option> options, GameContext p_gameContext)
      throws IllegalArgumentException {
    super(commandName, parameters, options);
    this.d_gameContext = p_gameContext;
  }

  /**
   * Validates that the command name is "example".
   *
   * @param p_commandName the provided command name
   * @throws IllegalArgumentException if the command name is not "example"
   */
  @Override
  protected void validateCommandName(String p_commandName) throws IllegalArgumentException {
    if (!"example".equals(p_commandName)) {
      throw new IllegalArgumentException(
          "Invalid command name: '" + p_commandName + "'. Expected command name is 'example'.");
    }
  }

  /**
   * Validates that exactly two parameters are provided.
   *
   * @param p_parameters the list of parameters
   * @throws IllegalArgumentException if the parameter count is incorrect
   */
  @Override
  protected void validateParameters(List<String> p_parameters) throws IllegalArgumentException {
    if (p_parameters == null || p_parameters.size() != 2) {
      throw new IllegalArgumentException(
          "Invalid parameters for 'example' command. Expected exactly 2 parameters, but received "
              + (p_parameters == null ? "none" : p_parameters.size())
              + ". Provided: "
              + p_parameters);
    }
  }

  /**
   * Validates that only "option1" or "option2" are used and that they have the correct number of
   * parameters.
   *
   * @param p_options the list of options
   * @throws IllegalArgumentException if an option is invalid or has an incorrect number of
   *     parameters
   */
  @Override
  protected void validateOptions(List<Option> p_options) throws IllegalArgumentException {
    if (p_options == null || p_options.isEmpty()) {
      return; // No options are fine
    }

    for (Option option : p_options) {
      String optionName = option.getOptionName();
      List<String> optionParams = option.getParameters();

      if (!"option1".equals(optionName) && !"option2".equals(optionName)) {
        throw new IllegalArgumentException(
            "Invalid option: '" + optionName + "'. Allowed options are 'option1' or 'option2'.");
      }

      if ("option1".equals(optionName) && optionParams.size() != 1) {
        throw new IllegalArgumentException(
            "Invalid parameter count for option 'option1'. Expected 1 parameter, but received "
                + optionParams.size()
                + ". Provided: "
                + optionParams);
      } else if ("option2".equals(optionName) && optionParams.size() != 2) {
        throw new IllegalArgumentException(
            "Invalid parameter count for option 'option2'. Expected 2 parameters, but received "
                + optionParams.size()
                + ". Provided: "
                + optionParams);
      }
    }
  }

  /**
   * Executes the command, adding a message to the game context.
   *
   * @param p_currentState the current game state
   * @return the updated game state
   */
  @Override
  public GameState execute(GameState p_currentState) {
    d_gameContext.addMessage(this.toString());
    return p_currentState;
  }
}
