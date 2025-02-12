package ca.concordia.fantm.warzone.application.engine;

import ca.concordia.fantm.warzone.application.state.GamePlayState;
import ca.concordia.fantm.warzone.application.state.ShutdownState;
import ca.concordia.fantm.warzone.application.state.StartupState;

/** Represents a view in the game that can render different game states. */
public interface GameView {

  /**
   * Renders the AcceptingCommandsState.
   *
   * @param p_state the accepting commands state to render
   */
  void render(StartupState p_state);

  /**
   * Renders the ShuttingDownState.
   *
   * @param p_state the shutting down state to render
   */
  void render(ShutdownState p_state);

  /**
   * Renders the GamePlayState.
   *
   * @param p_state the accepting commands state to render
   */
  void render(GamePlayState p_state);
}
