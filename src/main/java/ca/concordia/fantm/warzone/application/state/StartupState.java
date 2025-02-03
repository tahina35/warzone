package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.command.*;
import ca.concordia.fantm.warzone.application.engine.GameInput;
import ca.concordia.fantm.warzone.application.engine.GameView;

/**
 * Represents the startup state of the game. This state is responsible for processing commands
 * related to the game's initial setup.
 */
public class StartupState extends GameState {

  private final AbstractCommandFactory d_commandFactory;
  private final GameContext d_gameContext;

  /** Constructs a StartupState with a default command factory and game context. */
  public StartupState() {
    this(new StartupCommandFactory(), GameContext.getInstance());
  }

  /**
   * Constructs a StartupState with the specified command factory and game context.
   *
   * @param p_commandFactory The command factory used to create game commands.
   * @param p_gameContext The game context representing the current state of the game.
   */
  public StartupState(AbstractCommandFactory p_commandFactory, GameContext p_gameContext) {
    super();
    this.d_commandFactory = p_commandFactory;
    this.d_gameContext = p_gameContext;
  }

  /**
   * Accepts a GameView to render this state.
   *
   * @param p_view The game view used for rendering.
   */
  @Override
  public void accept(GameView p_view) {
    p_view.render(this);
  }

  /**
   * Processes user input and executes the corresponding command.
   *
   * @param p_input The input received from the player.
   * @return The next state of the game based on the executed command.
   */
  @Override
  public GameState process(GameInput p_input) {
    AbstractCommand l_command;
    try {
      l_command = d_commandFactory.createCommand(p_input.getCommand());
    } catch (InvalidCommandException e) {
      d_gameContext.addError(e.getMessage());
      return this; // Stay in the same state if the command is invalid
    }

    return l_command.execute(this);
  }
}
