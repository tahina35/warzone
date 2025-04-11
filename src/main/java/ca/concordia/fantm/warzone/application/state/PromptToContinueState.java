package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.engine.GameInput;
import ca.concordia.fantm.warzone.application.engine.GameView;
import ca.concordia.fantm.warzone.application.factory.ServiceFactory;
import ca.concordia.fantm.warzone.domain.service.TournamentService;
import java.util.Collection;
import java.util.List;

/** Represents the game state that prompts the user to press Enter to continue. */
public class PromptToContinueState extends GameState {

  /** The previous state of the game before the current action. */
  private final GameState d_prevState;

  /** The next state of the game after the current action. */
  private final GameState d_nextState;

  /** The tournament service instance */
  private final TournamentService d_tournamentService;

  /**
   * Constructs a new PromptToContinueState.
   *
   * @param p_prevState the previous state of the game.
   * @param p_nextState the next state of the game.
   */
  public PromptToContinueState(GameState p_prevState, GameState p_nextState) {
    this.d_prevState = p_prevState;
    this.d_nextState = p_nextState;
    this.d_tournamentService = ServiceFactory.getTournamentService();
  }

  /**
   * Renders this state using the provided view.
   *
   * @param p_view the view used for rendering.
   */
  @Override
  public void accept(GameView p_view) {
    if (!d_tournamentService.isTournamentActive()) {
      p_view.render(this);
    }
  }

  /**
   * Processes user input by prompting the user to press Enter and then returns the next game state.
   *
   * @param p_input the input received from the player.
   * @return the next state of the game.
   */
  @Override
  public GameState process(GameInput p_input) {
    if (!d_tournamentService.isTournamentActive()) {
      p_input.getCommand();
    }
    return d_nextState;
  }

  /**
   * Returns the name of the current phase.
   *
   * @return a string representing the current phase.
   */
  @Override
  public String getPhase() {
    return this.d_prevState.getPhase();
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
