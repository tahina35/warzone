package ca.concordia.fantm.warzone.application;

import ca.concordia.fantm.warzone.domain.Command;
import ca.concordia.fantm.warzone.domain.CommandService;
import ca.concordia.fantm.warzone.domain.CommandType;
import ca.concordia.fantm.warzone.domain.InvalidCommandException;
import java.util.List;

/** Represents the state of the game when it is accepting commands from the player. */
public class AcceptingCommandsState extends GameState {

  private final CommandService d_commandService;

  /**
   * Constructs an AcceptingCommandsState with the given command service.
   *
   * @param p_commandService the command service used to parse and execute commands
   */
  public AcceptingCommandsState(CommandService p_commandService) {
    super();
    this.d_commandService = p_commandService;
  }

  /**
   * Renders the current state using the provided game view.
   *
   * @param p_view the game view responsible for rendering
   */
  @Override
  public void render(GameView p_view) {
    p_view.render(this);
  }

  /**
   * Processes the player's input and determines the next game state.
   *
   * @param p_input the player's input command
   * @return the next game state based on the command
   */
  @Override
  public GameState process(GameInput p_input) {
    Command l_command;
    try {
      l_command = d_commandService.parseCommand(p_input.getCommand());
    } catch (InvalidCommandException e) {
      return this; // Stay in the same state if the command is invalid
    }

    if (l_command.getCommandType().equals(CommandType.QUIT)) {
      return new ShuttingDownState(); // Transition to shutting down state on quit command
    }

    d_commandService.execute(l_command);
    return this; // Remain in the accepting commands state
  }

  /**
   * Retrieves the history of executed commands.
   *
   * @return a list of past commands executed in the game
   */
  public List<Command> getCommandHistory() {
    return d_commandService.getCommandHistory();
  }
}
