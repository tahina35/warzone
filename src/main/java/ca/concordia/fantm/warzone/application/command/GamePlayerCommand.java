package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.domain.exceptions.GameplayException;
import ca.concordia.fantm.warzone.domain.service.GameplayService;
import java.util.List;

/**
 * Command for creating or removing game players
 *
 * <p>The {@code GamePlayerCommand} validates input parameters and options, ensures the correct
 * command name is used, and creates the players or removes the players of the game.
 */
public class GamePlayerCommand extends AbstractCommand {

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /** The domain layer service that encapsulates game play logic . */
  private final GameplayService d_gameplayService;

  /** The valid command name . */
  public static final String COMMAND_NAME = "gameplayer";

  /**
   * Constructs a new command with the specified name, parameters, and options.
   *
   * @param p_commandName the name of the command
   * @param p_parameters the list of parameters
   * @param p_options the list of options
   * @throws IllegalArgumentException if the command name, parameters, or options are invalid
   */
  public GamePlayerCommand(String p_commandName, List<String> p_parameters, List<Option> p_options)
      throws IllegalArgumentException {
    this(
        p_commandName,
        p_parameters,
        p_options,
        GameContext.getInstance(),
        new GameplayService(GameplayContext.getInstance()));
  }

  /**
   * Constructs a gameplayer command with the specified command name, parameters, options, and game
   * context.
   *
   * @param p_commandName the name of the command
   * @param p_parameters the list of parameters
   * @param p_options the list of options
   * @param p_gameContext the game context instance
   * @param p_gameplayService the game play service instance
   * @throws IllegalArgumentException if the command name or parameters are invalid
   */
  public GamePlayerCommand(
      String p_commandName,
      List<String> p_parameters,
      List<Option> p_options,
      GameContext p_gameContext,
      GameplayService p_gameplayService)
      throws IllegalArgumentException {
    super(p_commandName, p_parameters, p_options);
    this.d_gameContext = p_gameContext;
    this.d_gameplayService = p_gameplayService;
  }

  /**
   * Validates the gameplayer command name
   *
   * @param p_commandName the command name to validate
   * @throws IllegalArgumentException in case the command name is not valid
   */
  @Override
  protected void validateCommandName(String p_commandName) throws IllegalArgumentException {
    if (!COMMAND_NAME.equals(p_commandName)) {
      throw new IllegalArgumentException(
          "Invalid command name: '"
              + p_commandName
              + "'. Expected command name is '"
              + COMMAND_NAME
              + "'.");
    }
  }

  /**
   * Validate parameters of the gameplayer command
   *
   * @param p_parameters the parameters to validate
   * @throws IllegalArgumentException in case the parameters are not valid
   */
  @Override
  protected void validateParameters(List<String> p_parameters) throws IllegalArgumentException {
    if (p_parameters != null && !p_parameters.isEmpty()) {
      throw new IllegalArgumentException(
          "Invalid parameters for 'gameplayer' command. Expected no parameters.");
    }
  }

  /**
   * Validates the options of game player command
   *
   * @param p_options the options to validate
   * @throws IllegalArgumentException in case the options are not valid
   */
  @Override
  protected void validateOptions(List<Option> p_options) throws IllegalArgumentException {
    if (p_options == null || p_options.isEmpty()) {
      throw new IllegalArgumentException(
          "Expected an option, but none provided. Allowed options are 'add' or 'remove'.");
    }

    for (Option option : p_options) {
      String optionName = option.getOptionName();
      List<String> optionParams = option.getParameters();

      if (!"add".equals(optionName) && !"remove".equals(optionName)) {
        throw new IllegalArgumentException(
            "Invalid option: '" + optionName + "'. Allowed options are 'add' or 'remove'.");
      }

      if ("add".equals(optionName) && optionParams.size() != 1) {
        throw new IllegalArgumentException(
            "Invalid parameter count for option 'add'. Expected 1 parameter, but received "
                + optionParams.size()
                + ". Provided: "
                + optionParams);
      } else if ("remove".equals(optionName) && optionParams.size() != 1) {
        throw new IllegalArgumentException(
            "Invalid parameter count for option 'remove'. Expected 1 parameters, but received "
                + optionParams.size()
                + ". Provided: "
                + optionParams);
      }
    }
  }

  /**
   * Executes the command, adds a palyer to the game context player collection
   *
   * @param p_currentState the current game state
   * @return the updated game state
   */
  @Override
  public GameState execute(GameState p_currentState) {
    try {
      for (var l_option : d_options) {
        if (l_option.getOptionName().equals("add")) {
          var l_playerName = l_option.getParameters().getFirst();

          d_gameplayService.addPlayer(l_playerName);
          d_gameContext.addMessage("The player '" + l_playerName + "' was added to the game!");

        } else if (l_option.getOptionName().equals("remove")) {

          var l_playerName = l_option.getParameters().getFirst();

          d_gameplayService.removePlayer(l_playerName);
          d_gameContext.addMessage("The player '" + l_playerName + "' was removed!");
        }
      }

      return p_currentState;
    } catch (GameplayException e) {
      d_gameContext.addError(e.getMessage());
      return p_currentState;
    }
  }
}
