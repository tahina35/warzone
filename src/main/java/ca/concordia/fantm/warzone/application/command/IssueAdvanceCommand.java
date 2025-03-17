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
 * Command to issue an advance order.
 *
 * <p>This command processes an "advance" order to move armies from one country to another.
 */
public class IssueAdvanceCommand extends AbstractCommand implements PlayerCommand {

  /**
   * The unique name identifier for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory} during command
   * registration.
   */
  public static final String COMMAND_NAME = "advance";

  /**
   * The syntax description for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory}.
   */
  public static final String SYNTAX_DESCRIPTION =
      "advance <source_country> <destination_country> <num_armies>";

  private final IssueOrderService d_issueOrderService;
  private final GameContext d_gameContext;
  private Player d_player;

  /**
   * Constructs a new IssueAdvanceCommand.
   *
   * @param p_parameters the parameters for the command
   * @param p_options the options for the command
   * @throws IllegalArgumentException if the parameters or options are invalid
   */
  public IssueAdvanceCommand(List<String> p_parameters, List<Option> p_options)
      throws IllegalArgumentException {
    super(p_parameters, p_options);
    this.d_issueOrderService = new IssueOrderService();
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
              + "' command: Expected 3 parameters, the source country name, the destination country name, and the number of armies to advance.");
    }

    try {
      Integer.parseInt(p_parameters.get(2));
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException(
          "Invalid '" + COMMAND_NAME + "' command: The number of armies must be a number.");
    }
  }

  /**
   * Validates that no options are provided for the advance command.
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
   * Executes the advance command by issuing an advance order and moving to the next player if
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

      d_issueOrderService.issueAdvance(
          d_player, l_sourceCountryName, l_destinationCountryName, l_numArmies);

      d_logger.log(
          List.of(
              String.format(
                  "[%s Phase] Player '%s' issued an advance order from [%s] to [%s] with %d armies.",
                  p_currentState.getPhase(),
                  d_player.getName(),
                  l_sourceCountryName,
                  l_destinationCountryName,
                  l_numArmies)));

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
