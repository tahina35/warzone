package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.engine.GameInput;
import ca.concordia.fantm.warzone.application.engine.GameView;
import ca.concordia.fantm.warzone.domain.service.GameResult;
import java.util.Collection;
import java.util.List;

/**
 * Represents the state displaying tournament results.
 *
 * <p>This state is responsible for rendering the results and transitioning to the next state
 * (MapEditorState) upon processing input.
 */
public class TournamentResultsState extends GameState {

  /** List of game results from the tournament. */
  private final List<GameResult> d_results;

  /**
   * Constructs a TournamentResultsState with the specified game results.
   *
   * @param p_results the list of game results to display
   */
  public TournamentResultsState(List<GameResult> p_results) {
    this.d_results = p_results;
  }

  /**
   * Accepts a GameView to render the tournament results state.
   *
   * @param p_view the game view used for rendering
   */
  @Override
  public void accept(GameView p_view) {
    p_view.render(this);
  }

  /**
   * Processes user input and transitions to the next state.
   *
   * @param p_input the game input provided by the player
   * @return the next game state; in this case, a new MapEditorState
   */
  @Override
  public GameState process(GameInput p_input) {
    p_input.getCommand();
    return new MapEditorState();
  }

  /**
   * Returns command syntax descriptions for commands bound to this state.
   *
   * @return an empty list of command syntax descriptions
   */
  @Override
  public Collection<String> getCommandSyntaxDescriptions() {
    return List.of();
  }

  /**
   * Returns the current phase name of the game.
   *
   * @return a string representing the current phase ("Tournament Results")
   */
  @Override
  public String getPhase() {
    return "Tournament Results";
  }

  /**
   * Retrieves the list of tournament game results.
   *
   * @return the tournament game results
   */
  public List<GameResult> getResults() {
    return this.d_results;
  }
}
