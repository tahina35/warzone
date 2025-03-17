package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.commandfactory.AbstractCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.application.state.IssueOrdersState;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import ca.concordia.fantm.warzone.domain.service.IssueOrderService;
import java.util.List;

/**
 * Command to issue a deploy order for a player.
 *
 * <p>This command processes the deployment of reinforcements to a specified country. It validates
 * the command parameters and options, and upon execution, it delegates the deploy order to the
 * {@link IssueOrderService}. After successfully issuing the deploy order, it transitions to the
 * next player if the current state is an instance of {@link IssueOrdersState}.
 */
public class IssueDeployCommand extends AbstractCommand implements PlayerCommand {

  /**
   * The unique name identifier for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory} during command
   * registration.
   */
  public static final String COMMAND_NAME = "deploy";

  /**
   * The syntax description for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory}
   */
  public static final String SYNTAX_DESCRIPTION = "deploy <country_name> <num_reinforcements>";

  private final IssueOrderService d_issueOrderService;

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /** The player */
  private Player d_player;

  /**
   * Constructs a new deploy command with the specified parameters and options.
   *
   * @param p_parameters the list of parameters for the command; expected to contain the country
   *     name and the number of reinforcements to deploy.
   * @param p_options the list of options for the command; expected to be empty.
   * @throws IllegalArgumentException if the parameters or options are invalid.
   */
  public IssueDeployCommand(List<String> p_parameters, List<Option> p_options)
      throws IllegalArgumentException {
    super(p_parameters, p_options);
    this.d_issueOrderService = new IssueOrderService();
    this.d_gameContext = GameContext.getInstance();
    this.d_player = null;
  }

  /**
   * Validates the parameters for the deploy command.
   *
   * <p>The deploy command expects exactly two parameters: the country name and the number of
   * reinforcements. The second parameter must be a valid integer.
   *
   * @param p_parameters the list of parameters to validate.
   * @throws IllegalArgumentException if the number of parameters is not equal to two or if the
   *     reinforcement count is not a valid integer.
   */
  @Override
  protected void validateParameters(List<String> p_parameters) throws IllegalArgumentException {
    if (p_parameters.size() != 2) {
      throw new IllegalArgumentException(
          "Invalid '"
              + COMMAND_NAME
              + "' command: Expected two parameters, the country name and the number of reinforcements to deploy.");
    }

    try {
      Integer.parseInt(p_parameters.get(1));
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException(
          "Invalid '" + COMMAND_NAME + "' command: The number of reinforcements must be a number.");
    }
  }

  /**
   * Validates the options for the deploy command.
   *
   * <p>The deploy command does not accept any options.
   *
   * @param p_options the list of options to validate.
   * @throws IllegalArgumentException if any options are provided.
   */
  @Override
  protected void validateOptions(List<Option> p_options) throws IllegalArgumentException {
    if (p_options != null && !p_options.isEmpty()) {
      throw new IllegalArgumentException(
          "Invalid '" + COMMAND_NAME + "' command: Expected zero options.");
    }
  }

  /**
   * Executes the deploy command.
   *
   * <p>This method parses the command parameters to extract the target country name and the number
   * of reinforcements. It then uses the {@link IssueOrderService} to issue the deploy order for the
   * associated player. If the current game state is an instance of {@link IssueOrdersState}, the
   * command advances to the next player. In case of an {@link OrderException}, the error message is
   * added to the {@link GameContext}.
   *
   * @param p_currentState the current game state.
   * @return the game state after command execution (typically the same state, possibly with a new
   *     current player).
   */
  @Override
  public GameState execute(GameState p_currentState) {
    try {
      String l_countryName = d_parameters.get(0);
      int l_numReinforcements = Integer.parseInt(d_parameters.get(1));

      d_issueOrderService.issueDeploy(d_player, l_countryName, l_numReinforcements);

      d_logger.log(
          List.of(
              String.format(
                  "[%s Phase] Player '%s' issued a deploy order: %d reinforcements to [%s]",
                  p_currentState.getPhase(),
                  d_player.getName(),
                  l_numReinforcements,
                  l_countryName)));

      if (p_currentState instanceof IssueOrdersState l_state) {
        l_state.nextPlayer();
      }
    } catch (OrderException p_exception) {
      d_gameContext.addError(p_exception.getMessage());
    }
    return p_currentState;
  }

  /**
   * Sets the player associated with this command.
   *
   * @param p_player the player to set.
   */
  @Override
  public void setPlayer(Player p_player) {
    this.d_player = p_player;
  }
}
