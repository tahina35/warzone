package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.engine.GameInput;
import ca.concordia.fantm.warzone.application.engine.GameView;
import ca.concordia.fantm.warzone.application.logger.LogEntryBuffer;
import java.io.Serializable;
import java.util.Collection;

/**
 * Represents an abstract game state in the Warzone game. This class defines the basic structure for
 * different game states and provides methods to transition between states.
 */
public abstract class GameState implements Serializable {

  /** The logger for recording game events and actions. */
  protected final LogEntryBuffer d_logger = LogEntryBuffer.getInstance();

  /** Protected constructor to prevent direct instantiation. */
  protected GameState() {
    super();
  }

  /**
   * Returns the initial game state.
   *
   * @return an instance of {@link MapEditorState} representing the starting state.
   */
  public static GameState initial() {
    return new MapEditorState();
  }

  /**
   * Accepts a {@link GameView} to render or interact with the current game state.
   *
   * @param p_view the game view to interact with this state.
   */
  public abstract void accept(GameView p_view);

  /**
   * Processes a given {@link GameInput} and returns the next game state.
   *
   * @param p_input the game input to process.
   * @return the next game state based on the input provided.
   */
  public abstract GameState process(GameInput p_input);

  /**
   * Returns the name of the current phase.
   *
   * @return a string representing the current phase.
   */
  public abstract String getPhase();

  /**
   * Returns command syntax descriptions for commands bound to this state.
   *
   * @return an empty list
   */
  public abstract Collection<String> getCommandSyntaxDescriptions();
}
