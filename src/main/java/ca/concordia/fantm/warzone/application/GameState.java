package ca.concordia.fantm.warzone.application;

import ca.concordia.fantm.warzone.domain.CommandService;

/**
 * Represents a state in the game, defining behavior for rendering and processing input.
 *
 * <p>Subclasses should implement specific behaviors for different game states.
 */
public abstract class GameState {

  /**
   * Constructs a new {@code GameState}.
   *
   * <p>This constructor is protected to ensure that only subclasses can instantiate it.
   */
  protected GameState() {}

  /**
   * Returns the initial state of the game.
   *
   * @param p_commandService the command service used to handle commands
   * @return the initial game state
   */
  public static GameState initial(CommandService p_commandService) {
    return new AcceptingCommandsState(p_commandService);
  }

  /**
   * Renders the current state using the given game view.
   *
   * @param p_view the game view responsible for rendering
   */
  public abstract void render(GameView p_view);

  /**
   * Processes the player's input and determines the next game state.
   *
   * @param p_input the player's input command
   * @return the next game state based on the command
   */
  public abstract GameState process(GameInput p_input);
}
