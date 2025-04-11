package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.engine.GameInput;
import ca.concordia.fantm.warzone.application.engine.GameView;
import ca.concordia.fantm.warzone.application.factory.ServiceFactory;
import ca.concordia.fantm.warzone.application.logger.LogEntryBuffer;
import ca.concordia.fantm.warzone.domain.service.CardsService;
import java.util.Collection;
import java.util.List;

/**
 * Represents the game state where players are awarded cards. This state is responsible for handling
 * the logic of awarding cards and transitioning to the next phase.
 */
public class AwardCardsState extends GameState {

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /** The domain layer service that encapsulates cards logic . */
  private final CardsService d_cardsService;

  /** The logger for recording messages */
  private final LogEntryBuffer d_logger;

  /**
   * Constructs an {@code AwardCardsState} using the default game context and a new instance of
   * {@code CardsService}.
   */
  public AwardCardsState() {
    this(
        GameContext.getInstance(),
        ServiceFactory.createCardsService(),
        LogEntryBuffer.getInstance());
  }

  /**
   * Constructs an {@code AwardCardsState} with a specified game context and cards service.
   *
   * @param p_gameContext The game context containing game state and messages.
   * @param p_cardsService The service responsible for handling card-related logic.
   * @param p_logger The logger for recording messages
   */
  public AwardCardsState(
      GameContext p_gameContext, CardsService p_cardsService, LogEntryBuffer p_logger) {
    this.d_gameContext = p_gameContext;
    this.d_cardsService = p_cardsService;
    this.d_logger = p_logger;
  }

  /**
   * Accepts a {@code GameView} visitor to render this state.
   *
   * @param p_view The game view to render this state.
   */
  @Override
  public void accept(GameView p_view) {
    if (!ServiceFactory.getTournamentService().isTournamentActive()) {
      p_view.render(this);
    }
  }

  /**
   * Processes game input, awards cards to players, and transitions to the next game state.
   *
   * @param p_input The game input to process.
   * @return The next game state, which is {@code PromptToContinueState} leading to {@code
   *     AssignReinforcementsState}.
   */
  @Override
  public GameState process(GameInput p_input) {
    Collection<String> l_messages = d_cardsService.awardCards();

    if (l_messages.isEmpty()) {
      String l_message = "Nobody received any card.";
      d_gameContext.addMessage(l_message);
      d_logger.log(l_message, getPhase());
    } else {
      for (String l_message : l_messages) {
        d_gameContext.addMessage(l_message);
        d_logger.log(l_message, getPhase());
      }
    }

    return new PromptToContinueState(this, new EndOfRoundState());
  }

  /**
   * Gets the name of the current game phase.
   *
   * @return A string representing the phase name: "Award Cards".
   */
  @Override
  public String getPhase() {
    return "Award Cards";
  }

  /**
   * Gets the command syntax descriptions for this state. Currently, this state does not have any
   * commands.
   *
   * @return An empty collection of command syntax descriptions.
   */
  @Override
  public Collection<String> getCommandSyntaxDescriptions() {
    return List.of();
  }
}
