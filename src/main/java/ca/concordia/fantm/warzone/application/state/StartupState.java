package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.command.*;
import ca.concordia.fantm.warzone.application.engine.GameInput;
import ca.concordia.fantm.warzone.application.engine.GameView;

public class StartupState extends GameState {

  private final AbstractCommandFactory d_commandFactory;
  private final GameContext d_gameContext;

  public StartupState() {
    this(new StartupCommandFactory(), GameContext.getInstance());
  }

  /**
   * Constructs an AcceptingCommandsState with the given command service.
   *
   * @param p_gameContext
   */
  public StartupState(AbstractCommandFactory p_commandFactory, GameContext p_gameContext) {
    super();
    this.d_commandFactory = p_commandFactory;
    this.d_gameContext = p_gameContext;
  }

  /**
   * Renders the current state using the provided game view.
   *
   * @param p_view the game view responsible for rendering
   */
  @Override
  public void accept(GameView p_view) {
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
      l_command = d_commandFactory.createCommand(p_input.getCommand());
    } catch (InvalidCommandException e) {
      d_gameContext.addError(e.getMessage());
      return this; // Stay in the same state if the command is invalid
    }

    return l_command.execute(this);
  }
}
