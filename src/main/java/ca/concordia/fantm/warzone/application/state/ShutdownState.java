package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.engine.GameInput;
import ca.concordia.fantm.warzone.application.engine.GameView;
import java.util.Collection;
import java.util.List;

/**
 * Represents the shutdown state of the game. This state is reached when the game is shutting down
 * and does not transition to any other state.
 */
public class ShutdownState extends GameState {

  /** Constructs a new ShutdownState. */
  public ShutdownState() {}

  /**
   * Accepts a GameView to render the shutdown state.
   *
   * @param p_view the game view to render this state
   */
  @Override
  public void accept(GameView p_view) {
    p_view.render(this);
  }

  /**
   * Processes game input in the shutdown state. Since the game is shutting down, this state does
   * not transition to any other state.
   *
   * @param p_input the game input (ignored in this state)
   * @return this state itself, as no transitions occur
   */
  @Override
  public GameState process(GameInput p_input) {
    d_logger.log(
            List.of(System.lineSeparator(), "====== Game terminated ======")
    );
    return this;
  }

  /**
   * Returns the name of the current phase.
   *
   * @return a string representing the current phase.
   */
  @Override
  public String getPhase() {
    return "Shutdown";
  }

  /**
   * Returns command syntax descriptions for commands bound to this state.
   *
   * @return an empty list
   */
  @Override
  public Collection<String> getCommandSyntaxDescriptions() {
    return List.of();
  }
}
