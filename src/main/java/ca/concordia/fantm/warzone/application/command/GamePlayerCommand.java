package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.commandfactory.AbstractCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.factory.ServiceFactory;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.domain.exceptions.GameplayException;
import ca.concordia.fantm.warzone.domain.service.GameplayService;
import java.util.List;

/**
 * Command for creating or removing game players
 *
 * <p>The {@code GamePlayerCommand} validates input parameters and options, and adds or removes
 * players from the game.
 */
public class GamePlayerCommand extends AbstractCommand {
  /**
   * The unique name identifier for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory} during command
   * registration.
   */
  public static final String COMMAND_NAME = "gameplayer";

  /**
   * The syntax description for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory}
   */
  public static final String SYNTAX_DESCRIPTION =
      "gameplayer (-add <player_name> [<behavior>] | -remove <player_name>)...";

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /** The domain layer service that encapsulates game play logic . */
  private final GameplayService d_gameplayService;

  /**
   * Constructs a new command with the specified parameters, and options.
   *
   * @param p_parameters the list of parameters
   * @param p_options the list of options
   * @throws IllegalArgumentException if the parameters, or options are invalid
   */
  public GamePlayerCommand(List<String> p_parameters, List<Option> p_options)
      throws IllegalArgumentException {
    this(
        p_parameters, p_options, GameContext.getInstance(), ServiceFactory.createGameplayService());
  }

  /**
   * Constructs a gameplayer command with the specified parameters, options, and game context.
   *
   * @param p_parameters the list of parameters
   * @param p_options the list of options
   * @param p_gameContext the game context instance
   * @param p_gameplayService the game play service instance
   * @throws IllegalArgumentException if the parameters or options are invalid
   */
  public GamePlayerCommand(
      List<String> p_parameters,
      List<Option> p_options,
      GameContext p_gameContext,
      GameplayService p_gameplayService)
      throws IllegalArgumentException {
    super(p_parameters, p_options);
    this.d_gameContext = p_gameContext;
    this.d_gameplayService = p_gameplayService;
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
          "Invalid parameters for '" + COMMAND_NAME + "' command. Expected no parameters.");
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

    for (Option l_option : p_options) {
      String l_optionName = l_option.getOptionName();
      List<String> l_optionParams = l_option.getParameters();

      if (!"add".equals(l_optionName) && !"remove".equals(l_optionName)) {
        throw new IllegalArgumentException(
            "Invalid option: '" + l_optionName + "'. Allowed options are 'add' or 'remove'.");
      }

      if ("add".equals(l_optionName) && l_optionParams.size() != 1 && l_optionParams.size() != 2) {
        throw new IllegalArgumentException(
            "Invalid parameter count for option 'add'. Expected 1 or 2 parameters, but received "
                + l_optionParams.size()
                + ". Provided: "
                + l_optionParams);
      } else if ("remove".equals(l_optionName) && l_optionParams.size() != 1) {
        throw new IllegalArgumentException(
            "Invalid parameter count for option 'remove'. Expected 1 parameters, but received "
                + l_optionParams.size()
                + ". Provided: "
                + l_optionParams);
      }
    }
  }

  /**
   * Executes the command, adds a player to the game context player collection
   *
   * @param p_currentState the current game state
   * @return the updated game state
   */
  @Override
  public GameState execute(GameState p_currentState) {
    try {
      for (Option l_option : d_options) {
        if (l_option.getOptionName().equals("add")) {
          String l_playerName = l_option.getParameters().getFirst();
          String l_message;
          if (l_option.getParameters().size() == 1) {
            d_gameplayService.addPlayer(l_playerName, null);
            l_message = "Human player '" + l_playerName + "' was added to the game.";
          } else {
            String l_behavior = l_option.getParameters().get(1);
            d_gameplayService.addPlayer(l_playerName, l_behavior);
            l_message =
                "Computer player '"
                    + l_playerName
                    + "' with behavior '"
                    + l_behavior
                    + "' was added to the game.";
          }
          d_gameContext.addMessage(l_message);
          d_logger.log(l_message, p_currentState.getPhase());
        } else if (l_option.getOptionName().equals("remove")) {

          String l_playerName = l_option.getParameters().getFirst();

          d_gameplayService.removePlayer(l_playerName);
          String l_message = "Player '" + l_playerName + "' was removed.";
          d_gameContext.addMessage(l_message);
          d_logger.log(l_message, p_currentState.getPhase());
        }
      }

      return p_currentState;
    } catch (GameplayException e) {
      d_gameContext.addError(e.getMessage());
      return p_currentState;
    }
  }
}
