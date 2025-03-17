package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.engine.GameInput;
import ca.concordia.fantm.warzone.application.engine.GameView;
import ca.concordia.fantm.warzone.domain.service.ReinforcementsService;
import java.util.Collection;
import java.util.List;
import java.util.ArrayList;

/**
 * Represent the assign reinforcements state of the game responsible for processing commands related
 * to ...
 */
public class AssignReinforcementsState extends GameState {

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /** The domain layer service that encapsulates game play logic . */
  private final ReinforcementsService d_reinforcementsService;

  /**
   * Default constructor that initializes the state using the default game context and a new
   * ReinforcementsService.
   */
  public AssignReinforcementsState() {
    this(GameContext.getInstance(), new ReinforcementsService());
  }

  /**
   * Default constructor initializes with a {@link ReinforcementsService}
   *
   * @param p_gameContext The game context maintaining game state.
   * @param p_reinforcementsService the {@link ReinforcementsService} managing domain business
   *     related to reinforcements.
   */
  public AssignReinforcementsState(
      GameContext p_gameContext, ReinforcementsService p_reinforcementsService) {
    super();

    this.d_gameContext = p_gameContext;
    this.d_reinforcementsService = p_reinforcementsService;
  }

  /**
   * Accepts a GameView to render this state.
   *
   * @param p_view The game view used for rendering
   */
  @Override
  public void accept(GameView p_view) {
    p_view.render(this);
  }

  /**
   * Assign a number of armies to each player in each turn
   *
   * @param p_input The input received from the player.
   * @return The next state of the game based on the executed command.
   */
  @Override
  public GameState process(GameInput p_input) {

    var l_messages = d_reinforcementsService.assignReinforcements();
    List<String> l_logMessages = new ArrayList<>();
    for (String l_Message : l_messages) {
      d_gameContext.addMessage(l_Message);
      l_logMessages.add("[" + getPhase() + " Phase] " + l_Message);
    }
    l_logMessages.add(System.lineSeparator());
    d_logger.log(l_logMessages);

    return new PromptToContinueState(this, new IssueOrdersState());
  }

  /**
   * Returns the name of the current phase.
   *
   * @return a string representing the current phase.
   */
  @Override
  public String getPhase() {
    return "Assign Reinforcements";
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
