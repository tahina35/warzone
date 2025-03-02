package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.engine.GameInput;
import ca.concordia.fantm.warzone.application.engine.GameView;

/** Represents the game state that prompts the user to press Enter to continue. */
public class PromptToContinueState extends GameState {

  private final GameState d_nextState;

  /**
   * Constructs a new PromptToContinueState.
   *
   * @param p_nextState the next state of the game.
   */
  public PromptToContinueState(GameState p_nextState) {
    this.d_nextState = p_nextState;
  }

  /**
   * Renders this state using the provided view.
   *
   * @param p_view the view used for rendering.
   */
  @Override
  public void accept(GameView p_view) {
    p_view.render(this);
  }

  /**
   * Processes user input by prompting the user to press Enter and then returns the next game state.
   *
   * @param p_input the input received from the player.
   * @return the next state of the game.
   */
  @Override
  public GameState process(GameInput p_input) {
    p_input.getCommand();
    return d_nextState;
  }
}
