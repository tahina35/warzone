package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.commandfactory.AbstractCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.factory.ServiceFactory;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.application.state.IssueOrdersState;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import ca.concordia.fantm.warzone.domain.service.IssueOrderService;
import java.util.List;

/**
 * Command to issue an airlift order.
 *
 * <p>This command processes an "airlift" order to move armies from one country to another, ignoring
 * adjacency constraints. The player must have an airlift card to perform this action.
 */
public class IssueAirliftCommand extends AbstractCommand implements PlayerCommand {

  /**
   * The unique name identifier for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory} during command
   * registration.
   */
  public static final String COMMAND_NAME = "airlift";

  /**
   * The syntax description for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory}.
   */
  public static final String SYNTAX_DESCRIPTION =
      "airlift <source_country> <destination_country> <num_armies>";

  private final IssueOrderService d_issueOrderService;

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /** The player */
  private Player d_player;

  /**
   * Constructs a new AirliftCommand.
   *
   * @param p_parameters the parameters for the command
   * @param p_options the options for the command
   * @throws IllegalArgumentException if the parameters or options are invalid
   */
  public IssueAirliftCommand(List<String> p_parameters, List<Option> p_options)
      throws IllegalArgumentException {
    super(p_parameters, p_options);
    this.d_issueOrderService = ServiceFactory.createIssueOrderService();
    this.d_gameContext = GameContext.getInstance();
    this.d_player = null;
  }

  /**
   * Validates that exactly three parameters are provided and that the third parameter is an
   * integer.
   *
   * @param p_parameters the command parameters
   * @throws IllegalArgumentException if the parameters are invalid
   */
  @Override
  protected void validateParameters(List<String> p_parameters) throws IllegalArgumentException {
    if (p_parameters.size() != 3) {
      throw new IllegalArgumentException(
          "Invalid '"
              + COMMAND_NAME
              + "' command: Expected 3 parameters: source country, destination country, and number of armies.");
    }
    try {
      Integer.parseInt(p_parameters.get(2));
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException(
          "Invalid '" + COMMAND_NAME + "' command: The number of armies must be a number.");
    }
  }

  /**
   * Validates that no options are provided for the airlift command.
   *
   * @param p_options the command options
   * @throws IllegalArgumentException if any options are provided
   */
  @Override
  protected void validateOptions(List<Option> p_options) throws IllegalArgumentException {
    if (p_options != null && !p_options.isEmpty()) {
      throw new IllegalArgumentException(
          "Invalid '" + COMMAND_NAME + "' command: Expected zero options.");
    }
  }

  /**
   * Executes the airlift command by issuing an airlift order and moving to the next player if
   * applicable.
   *
   * @param p_currentState the current game state
   * @return the updated game state after executing the command
   */
  @Override
  public GameState execute(GameState p_currentState) {
    try {

      String l_sourceCountryName = d_parameters.get(0);
      String l_destinationCountryName = d_parameters.get(1);
      int l_numArmies = Integer.parseInt(d_parameters.get(2));

      d_issueOrderService.issueAirlift(
          d_player, l_sourceCountryName, l_destinationCountryName, l_numArmies);

      d_logger.log(
          String.format(
              "Player '%s' issued an airlift order from [%s] to [%s] with %d armies.",
              d_player.getName(), l_sourceCountryName, l_destinationCountryName, l_numArmies),
          p_currentState.getPhase());

      if (p_currentState instanceof IssueOrdersState l_state) {
        l_state.nextPlayer();
      }
    } catch (OrderException p_exception) {
      d_gameContext.addError(p_exception.getMessage());
    }
    return p_currentState;
  }

  /**
   * Sets the player who issued the command.
   *
   * @param p_player the player issuing the command
   */
  @Override
  public void setPlayer(Player p_player) {
    this.d_player = p_player;
  }
}
