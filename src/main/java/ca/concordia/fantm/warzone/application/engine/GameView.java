package ca.concordia.fantm.warzone.application.engine;

import ca.concordia.fantm.warzone.application.state.CommandPromptState;
import ca.concordia.fantm.warzone.application.state.ShutdownState;
import ca.concordia.fantm.warzone.application.state.StartupState;

/** Represents a view in the game that can render different game states. */
public interface GameView {

  /**
   * Renders the ShuttingDownState.
   *
   * @param p_state the shutting down state to render
   */
  void render(ShutdownState p_state);

  /**
   * Renders the CommandPromptState.
   *
   * @param p_state state to render
   */
  void render(CommandPromptState p_state);

  /**
   * Renders the StartupState.
   *
   * @param p_state state to render
   */
  void render(StartupState p_state);
}
