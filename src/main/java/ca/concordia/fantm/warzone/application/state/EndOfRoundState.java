package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.engine.GameInput;
import ca.concordia.fantm.warzone.application.engine.GameView;
import ca.concordia.fantm.warzone.application.factory.ServiceFactory;
import ca.concordia.fantm.warzone.application.logger.LogEntryBuffer;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.service.RoundService;
import ca.concordia.fantm.warzone.domain.service.TournamentService;
import java.util.Collection;
import java.util.List;

/**
 * Represents the state at the end of a round.
 *
 * <p>This state handles end-of-round logic by processing ceasefires, logging messages, and
 * transitioning to the next state.
 */
public class EndOfRoundState extends GameState {

  /** The game context containing state and messages. */
  private final GameContext d_gameContext;

  /** The service that encapsulates round logic. */
  private final RoundService d_roundService;

  /** The logger used for recording messages. */
  private final LogEntryBuffer d_logger;

  /** The tournament service instance */
  private final TournamentService d_tournamentService;

  /** Constructs an EndOfRoundState using default singleton instances. */
  public EndOfRoundState() {
    this(
        GameContext.getInstance(),
        ServiceFactory.getRoundService(),
        LogEntryBuffer.getInstance(),
        ServiceFactory.getTournamentService());
  }

  /**
   * Constructs an EndOfRoundState with specified dependencies.
   *
   * @param p_gameContext the game context instance
   * @param p_roundService the round service instance
   * @param p_logger the logger instance
   * @param p_tournamentService the tournament service
   */
  public EndOfRoundState(
      GameContext p_gameContext,
      RoundService p_roundService,
      LogEntryBuffer p_logger,
      TournamentService p_tournamentService) {
    this.d_gameContext = p_gameContext;
    this.d_roundService = p_roundService;
    this.d_logger = p_logger;
    this.d_tournamentService = p_tournamentService;
  }

  /**
   * Accepts a {@code GameView} visitor to render this state.
   *
   * @param p_view the game view used for rendering
   */
  @Override
  public void accept(GameView p_view) {
    // Nothing to render in this state.
  }

  /**
   * Processes game input and transitions to the next state.
   *
   * <p>It logs a general "Round is over" message, processes additional end-of-round messages, and
   * then returns the next game state.
   *
   * @param p_input the game input to process
   * @return the next game state
   */
  @Override
  public GameState process(GameInput p_input) {
    List<String> l_results = d_roundService.handleEndOfRound();

    d_gameContext.addMessage("Round is over.");
    d_logger.log("Round is over.", getPhase());

    for (String l_result : l_results) {
      d_gameContext.addMessage(l_result);
      d_logger.log(l_result, getPhase());
    }

    if (!d_roundService.isGameOver()) {
      if (d_tournamentService.isTournamentActive()) {
        return new TournamentState();
      }
      return new PromptToContinueState(this, new AssignReinforcementsState());
    }

    Player l_winner = d_roundService.getGameWinner();
    if (l_winner != null) {
      d_gameContext.addMessage(String.format("%s has won the game!", l_winner.getName()));
      d_logger.log(String.format("%s has won the game!", l_winner.getName()));
    } else {
      d_gameContext.addMessage("All players have been defeated. The game ends in a draw!");
      d_logger.log("All players have been defeated. The game ends in a draw!");
    }

    if (d_tournamentService.isTournamentActive()) {
      return new TournamentState();
    }

    return new PromptToContinueState(this, new MapEditorState());
  }

  /**
   * Gets the name of the current game phase.
   *
   * @return a string representing the phase name: "End of Round"
   */
  @Override
  public String getPhase() {
    return "End of Round";
  }

  /**
   * Gets the command syntax descriptions for this state.
   *
   * @return an empty collection since this state does not support commands
   */
  @Override
  public Collection<String> getCommandSyntaxDescriptions() {
    return List.of();
  }
}
