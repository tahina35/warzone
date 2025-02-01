package ca.concordia.fantm.warzone.application;

/**
 * Represents the game state where the game is shutting down.
 *
 * <p>In this state, no further commands are processed, and the game remains in this state until
 * termination.
 */
public class ShuttingDownState extends GameState {

  /** Constructs a new {@code ShuttingDownState}. */
  public ShuttingDownState() {}

  /**
   * Renders the shutting down state using the provided game view.
   *
   * @param p_view the game view responsible for rendering
   */
  @Override
  public void render(GameView p_view) {
    p_view.render(this);
  }

  /**
   * Processes the player's input. Since the game is shutting down, it remains in this state.
   *
   * @param p_input the player's input command
   * @return this state, as no further processing occurs
   */
  @Override
  public GameState process(GameInput p_input) {
    return this;
  }
}
