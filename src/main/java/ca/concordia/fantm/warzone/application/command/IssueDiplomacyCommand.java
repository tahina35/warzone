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

/** Command to issue a diplomacy order. */
public class IssueDiplomacyCommand extends AbstractCommand implements PlayerCommand {

  /**
   * The unique name identifier for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory} during command
   * registration.
   */
  public static final String COMMAND_NAME = "negotiate";

  /**
   * The syntax description for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory}.
   */
  public static final String SYNTAX_DESCRIPTION = "negotiate <player_name>";

  /** Service responsible for issuing orders. */
  private final IssueOrderService d_issueOrderService;

  /** Singleton instance holding the game context. */
  private final GameContext d_gameContext;

  /** The player associated with this command. */
  private Player d_player;

  /**
   * Constructs a new diplomacy command.
   *
   * @param p_parameters list of command parameters
   * @param p_options list of command options
   * @throws IllegalArgumentException if parameters or options are invalid
   */
  public IssueDiplomacyCommand(List<String> p_parameters, List<Option> p_options)
      throws IllegalArgumentException {
    super(p_parameters, p_options);
    this.d_issueOrderService = ServiceFactory.createIssueOrderService();
    this.d_gameContext = GameContext.getInstance();
    this.d_player = null;
  }

  /**
   * Validates that exactly one parameter is provided.
   *
   * @param p_parameters list of command parameters
   * @throws IllegalArgumentException if parameter count is not one
   */
  @Override
  protected void validateParameters(List<String> p_parameters) throws IllegalArgumentException {
    if (p_parameters.size() != 1) {
      throw new IllegalArgumentException(
          "Invalid '" + COMMAND_NAME + "' command: Expected 1 parameter, the target player name.");
    }
  }

  /**
   * Validates that no options are provided.
   *
   * @param p_options list of command options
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
   * Executes the diplomacy command.
   *
   * @param p_currentState current game state
   * @return updated game state
   */
  @Override
  public GameState execute(GameState p_currentState) {
    try {
      String l_targetPlayerName = d_parameters.getFirst();

      d_issueOrderService.issueDiplomacy(d_player, l_targetPlayerName);

      d_logger.log(
          String.format(
              "Player '%s' issued a diplomacy order targeting player '%s'.",
              d_player.getName(), l_targetPlayerName),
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
   * Sets the player issuing this command.
   *
   * @param p_player the player instance
   */
  @Override
  public void setPlayer(Player p_player) {
    this.d_player = p_player;
  }
}
