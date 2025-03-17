package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.commandfactory.AbstractCommandFactory;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.application.state.IssueOrdersState;
import java.util.List;

/**
 * Command class used to signal the end of the current player's turn and to progress the game state
 * accordingly.
 *
 * <p>This command is identified by the {@link #COMMAND_NAME} field, which is utilized via
 * reflection by the {@link AbstractCommandFactory} during command registration.
 */
public class DoneCommand extends AbstractCommand {

  /**
   * The unique name identifier for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory} during command
   * registration.
   */
  public static final String COMMAND_NAME = "done";

  /**
   * The syntax description for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory}
   */
  public static final String SYNTAX_DESCRIPTION = "done";

  /**
   * Constructs an instance of {@code DoneCommand} with the specified parameters and options.
   *
   * @param p_parameters The parameters for the command, which should be empty for this command.
   * @param p_options The options for the command, which should be empty for this command.
   */
  public DoneCommand(List<String> p_parameters, List<Option> p_options) {
    super(p_parameters, p_options);
  }

  /**
   * Validates that no parameters are provided for this command.
   *
   * <p>If any parameters are provided, an {@link IllegalArgumentException} is thrown.
   *
   * @param p_parameters The list of parameters to validate.
   * @throws IllegalArgumentException if the list of parameters is not empty.
   */
  @Override
  protected void validateParameters(List<String> p_parameters) throws IllegalArgumentException {
    if (p_parameters != null && !p_parameters.isEmpty()) {
      throw new IllegalArgumentException(
          "Invalid '" + COMMAND_NAME + "' command: Expected zero parameters.");
    }
  }

  /**
   * Validates that no options are provided for this command.
   *
   * <p>If any options are provided, an {@link IllegalArgumentException} is thrown.
   *
   * @param p_options The list of options to validate.
   * @throws IllegalArgumentException if the list of options is not empty.
   */
  @Override
  protected void validateOptions(List<Option> p_options) throws IllegalArgumentException {
    if (p_options != null && !p_options.isEmpty()) {
      throw new IllegalArgumentException(
          "Invalid '" + COMMAND_NAME + "' command: Expected zero options.");
    }
  }

  /**
   * Executes the command by performing the necessary state transitions.
   *
   * <p>This method is only valid when the current game state is an instance of {@link
   * IssueOrdersState}. It removes the current player from the game state and selects the next
   * player.
   *
   * @param p_currentState The current game state.
   * @return The updated game state after executing the command.
   * @throws IllegalArgumentException if the current state is not an instance of {@link
   *     IssueOrdersState}.
   */
  @Override
  public GameState execute(GameState p_currentState) {
    if (!(p_currentState instanceof IssueOrdersState l_state)) {
      throw new IllegalArgumentException(
          "DoneCommand can only be executed in the IssueOrdersState.");
    }
    d_logger.log(
        List.of(
            "["
                + p_currentState.getPhase()
                + " Phase] "
                + l_state.getCurrentPlayer().getName()
                + " ended their turn."));
    l_state.removeCurrentPlayer();
    l_state.nextPlayer();
    return l_state;
  }
}
