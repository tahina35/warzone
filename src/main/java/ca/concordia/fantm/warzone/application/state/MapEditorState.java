package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.command.AbstractCommand;
import ca.concordia.fantm.warzone.application.command.AbstractCommandFactory;
import ca.concordia.fantm.warzone.application.command.InvalidCommandException;
import ca.concordia.fantm.warzone.application.command.MapEditorCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.engine.GameInput;
import ca.concordia.fantm.warzone.application.engine.GameView;

/**
 * Represent the map editor state of the game. It is responsible for processing command related to
 * map editor.
 */
public class MapEditorState extends GameState {
  private final AbstractCommandFactory d_commandFactory;
  private final GameContext d_gameContext;

  /** Construct a MapEditorState with a command factory and game context */
  public MapEditorState() {
    this(new MapEditorCommandFactory(), GameContext.getInstance());
  }

  /**
   * Construct a MapEditorState with the specified command factory and game context
   *
   * @param p_commandFactory the command used to create game command
   * @param p_gameContext the game context representing the current state of the game
   */
  public MapEditorState(AbstractCommandFactory p_commandFactory, GameContext p_gameContext) {
    super();
    this.d_commandFactory = p_commandFactory;
    this.d_gameContext = p_gameContext;
  }

  /**
   * Accepts a GameView to render this state.
   *
   * @param p_view The game view used for rendering
   */
  @Override
  public void accept(GameView p_view) {
    p_view.render(this);
  }

  /**
   * processes user input and executes the corresponding command.
   *
   * @param p_input The input received from the player
   * @return the next state of the game based on the executed command.
   */
  @Override
  public GameState process(GameInput p_input) {
    AbstractCommand l_command;
    try {
      l_command = d_commandFactory.createCommand(p_input.getCommand());
    } catch (InvalidCommandException e) {
      d_gameContext.addError(e.getMessage());
      return this;
    }
    return l_command.execute(this);
  }
}
