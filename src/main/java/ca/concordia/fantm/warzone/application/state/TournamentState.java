package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.engine.GameInput;
import ca.concordia.fantm.warzone.application.engine.GameView;
import ca.concordia.fantm.warzone.application.factory.ServiceFactory;
import ca.concordia.fantm.warzone.domain.service.TournamentService;
import java.util.Collection;
import java.util.List;

/**
 * Represents the tournament state within the game engine.
 *
 * <p>Handles tournament logic by delegating to the TournamentService and transitioning between game
 * phases.
 */
public class TournamentState extends GameState {

  /** The TournamentService instance used to manage tournament operations. */
  private final TournamentService d_tournamentService;

  /** Constructs a TournamentState with the default TournamentService. */
  public TournamentState() {
    this(ServiceFactory.getTournamentService());
  }

  /**
   * Constructs a TournamentState with a specified TournamentService.
   *
   * @param p_tournamentService the TournamentService instance
   */
  public TournamentState(TournamentService p_tournamentService) {
    super();
    this.d_tournamentService = p_tournamentService;
  }

  /**
   * Accepts a GameView to render this state.
   *
   * @param p_view the game view used for rendering
   */
  @Override
  public void accept(GameView p_view) {
    // Nothing to render
  }

  /**
   * Processes the current state based on input and transitions to the next state.
   *
   * @param p_input the game input provided by the user
   * @return the next GameState
   * @throws IllegalStateException if the tournament is not active
   */
  @Override
  public GameState process(GameInput p_input) {
    if (!d_tournamentService.isTournamentActive()) {
      throw new IllegalStateException("Tournament is not active.");
    }

    if (d_tournamentService.isTournamentOver()) {
      d_tournamentService.handleTournamentOver();
      return new TournamentResultsState(d_tournamentService.getResults());
    }

    if (!d_tournamentService.isMapSeriesActive()) {
      d_tournamentService.startMapSeries();
      return this;
    }

    if (d_tournamentService.isMapSeriesOver()) {
      d_tournamentService.handleMapSeriesOver();
      return this;
    }

    if (!d_tournamentService.isGameActive()) {
      d_tournamentService.startGame();
      return this;
    }

    if (d_tournamentService.isGameOver()) {
      d_tournamentService.handleGameOver();
      return this;
    }

    d_tournamentService.startRound();
    return new AssignReinforcementsState();
  }

  /**
   * Returns command syntax descriptions for commands bound to this state.
   *
   * @return an empty collection of command syntax descriptions
   */
  @Override
  public Collection<String> getCommandSyntaxDescriptions() {
    return List.of();
  }

  /**
   * Returns the current phase of the game.
   *
   * @return a string representing the current phase ("Tournament")
   */
  @Override
  public String getPhase() {
    return "Tournament";
  }
}
