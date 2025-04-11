package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.commandfactory.AbstractCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.factory.ServiceFactory;
import ca.concordia.fantm.warzone.application.state.AssignReinforcementsState;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.exceptions.GameplayException;
import ca.concordia.fantm.warzone.domain.service.GameplayService;
import java.util.Collection;
import java.util.List;

/**
 * Command for assigning countries to players
 *
 * <p>The {@code AssignCountriesCommand} validates input parameters, ensures the correct command
 * name is used, and assigns countries defined in {@link GameMap} to players. Upon successful
 * execution, it updates the {@link Player} with the loaded countries for each player.
 */
public class AssignCountriesCommand extends AbstractCommand {
  /**
   * The unique name identifier for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory} during command
   * registration.
   */
  public static final String COMMAND_NAME = "assigncountries";

  /**
   * The syntax description for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory}
   */
  public static final String SYNTAX_DESCRIPTION = "assigncountries";

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /** The domain layer service that encapsulates game play logic . */
  private final GameplayService d_gameplayService;

  /**
   * Constructs a new command with the specified name, parameters, and options.
   *
   * @param p_parameters the list of parameters
   * @param p_options the list of options
   * @throws IllegalArgumentException if the parameters, or options are invalid
   */
  public AssignCountriesCommand(List<String> p_parameters, List<Option> p_options)
      throws IllegalArgumentException {
    this(
        p_parameters, p_options, GameContext.getInstance(), ServiceFactory.createGameplayService());
  }

  /**
   * Constructs a assignCountries command with the specified parameters, options, and game context.
   *
   * @param p_parameters the list of parameters
   * @param p_options the list of options
   * @param p_gameContext the {@link GameContext} managing game state.
   * @param p_gameplayService the {@link GameplayService} managing domain business related to
   *     gameplay.
   * @throws IllegalArgumentException if the parameters or options are invalid
   */
  public AssignCountriesCommand(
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
   * Validate parameters of the assigncountries command
   *
   * @param p_parameters the parameters to validate
   * @throws IllegalArgumentException if the parameters are not valid
   */
  @Override
  protected void validateParameters(List<String> p_parameters) throws IllegalArgumentException {
    if (p_parameters != null && !p_parameters.isEmpty()) {
      throw new IllegalArgumentException(
          "The '"
              + COMMAND_NAME
              + "' command does not accept parameters. Provided parameters: "
              + p_parameters);
    }
  }

  /**
   * Validates the options of assigncountries command
   *
   * @param p_options the options to validate
   * @throws IllegalArgumentException if the options are not valid
   */
  @Override
  protected void validateOptions(List<Option> p_options) throws IllegalArgumentException {
    if (p_options != null && !p_options.isEmpty()) {
      throw new IllegalArgumentException(
          "The '"
              + COMMAND_NAME
              + "' command does not accept options. Provided options: "
              + p_options);
    }
  }

  /**
   * Executes the command, distribute countries randomly between the players
   *
   * @param p_currentState the current game state
   * @return the updated game state
   */
  @Override
  public GameState execute(GameState p_currentState) {
    try {
      Collection<Player> l_players = d_gameplayService.assignCountries();

      // Display the players' countries
      for (Player l_player : l_players) {
        d_gameContext.addMessage(l_player.getName() + " countries:");

        for (Country l_playerCountry : l_player.getCountries()) {
          d_gameContext.addMessage("- " + l_playerCountry.getName());
          d_logger.log(
              String.format(
                  "The country '%s'  has been assigned to player: %s.",
                  l_playerCountry.getName(), l_player.getName()),
              p_currentState.getPhase());
        }

        d_gameContext.addMessage("-----------------");
      }

      return new AssignReinforcementsState();

    } catch (GameplayException e) {
      d_gameContext.addError(e.getMessage());
      return p_currentState;
    }
  }
}
