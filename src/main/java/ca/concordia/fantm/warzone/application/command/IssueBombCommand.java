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
 * Command to issue a bomb order.
 *
 * <p>This command processes a "bomb" order to "bomb" a target country, which loses half of their
 * armies units
 */
public class IssueBombCommand extends AbstractCommand implements PlayerCommand {

  /**
   * The unique name identifier for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory} during command
   * registration.
   */
  public static final String COMMAND_NAME = "bomb";

  /**
   * The syntax description for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory}.
   */
  public static final String SYNTAX_DESCRIPTION = "bomb <target_country>";

  private final IssueOrderService d_issueOrderService;

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /** The player */
  private Player d_player;

  /**
   * Construcs a new BombCommand
   *
   * @param p_parameters the parameters for the command
   * @param p_options the options for the command
   * @throws IllegalArgumentException if the parameter or the option are invalid
   */
  public IssueBombCommand(List<String> p_parameters, List<Option> p_options)
      throws IllegalArgumentException {
    super(p_parameters, p_options);
    this.d_issueOrderService = ServiceFactory.createIssueOrderService();
    this.d_gameContext = GameContext.getInstance();
    this.d_player = null;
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

  /**
   * Validates that exactly 1 paramater is provided
   *
   * @param p_parameters the command parameters
   * @throws IllegalArgumentException if the parameters are invalid
   */
  @Override
  protected void validateParameters(List<String> p_parameters) throws IllegalArgumentException {
    if (p_parameters.size() != 1) {
      throw new IllegalArgumentException(
          "Invalid '" + COMMAND_NAME + "' command: Expected 1 parameters: target country.");
    }
  }

  /**
   * Validates no option is provided
   *
   * @param p_options the command option
   * @throws IllegalArgumentException if one or more options are provided
   */
  @Override
  protected void validateOptions(List<Option> p_options) throws IllegalArgumentException {
    if (p_options != null && !p_options.isEmpty()) {
      throw new IllegalArgumentException(
          "Invalid '" + COMMAND_NAME + "' command: Expected zero options.");
    }
  }

  /**
   * Executes the bomb command by issuing a bomb command and moving to the next player if applicable
   *
   * @param p_currentState the current game state
   * @return the updated game state after executing the command
   */
  @Override
  public GameState execute(GameState p_currentState) {
    try {
      String l_targetCountry = d_parameters.get(0);
      d_issueOrderService.issueBomb(d_player, l_targetCountry);
      d_logger.log(
          String.format(
              "Player '%s' issued a bomb order targeting country '%s'.",
              d_player.getName(), l_targetCountry),
          p_currentState.getPhase());
      if (p_currentState instanceof IssueOrdersState l_state) {
        l_state.nextPlayer();
      }
    } catch (OrderException p_e) {
      d_gameContext.addError(p_e.getMessage());
    }

    return p_currentState;
  }
}
