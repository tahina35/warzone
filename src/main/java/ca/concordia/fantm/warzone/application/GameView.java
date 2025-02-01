package ca.concordia.fantm.warzone.application;

/** Represents a view in the game that can render different game states. */
public interface GameView {

  /**
   * Renders the AcceptingCommandsState.
   *
   * @param p_state the accepting commands state to render
   */
  void render(AcceptingCommandsState p_state);

  /**
   * Renders the ShuttingDownState.
   *
   * @param p_state the shutting down state to render
   */
  void render(ShuttingDownState p_state);
}
