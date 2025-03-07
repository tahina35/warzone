package ca.concordia.fantm.warzone.application.engine;

import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.application.state.ShutdownState;

/**
 * The {@code GameEngine} class is responsible for managing the execution flow of the game. It
 * continuously processes game states and user input to drive the game forward.
 */
public class GameEngine {

  /** Represents the input mechanism for the game, providing commands entered by the player. */
  private final GameInput d_input;

  /** Represents a view in the game that can render different game states. */
  private final GameView d_view;

  /**
   * Constructs a {@code GameEngine} with the specified input handler, view renderer, and command
   * service.
   *
   * @param p_input the game input handler for processing user commands
   * @param p_view the game view responsible for rendering output
   */
  public GameEngine(GameInput p_input, GameView p_view) {
    this.d_input = p_input;
    this.d_view = p_view;
  }

  /**
   * Starts and runs the game loop. The game engine continuously processes game states and user
   * input until the game enters a shutting-down state.
   */
  public void run() {
    boolean l_running = true;
    GameState l_state = GameState.initial();

    while (l_running) {
      if (l_state instanceof ShutdownState) {
        l_running = false;
      }

      l_state.accept(d_view);
      l_state = l_state.process(d_input);
    }
  }
}
