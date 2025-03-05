package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.application.engine.GameInput;
import ca.concordia.fantm.warzone.application.engine.GameView;
import ca.concordia.fantm.warzone.domain.Player;
import java.util.Collection;
import java.util.List;

/**
 * Represents the state in which players execute their orders.
 *
 * <p>In this state, the game processes the execution of orders previously issued by the players.
 */
public class ExecuteOrdersState extends GameState {

  private final GameContext d_gameContext;

  /** Constructs a new instance of the ExecuteOrdersState */
  public ExecuteOrdersState() {
    this(GameContext.getInstance());
  }

  /**
   * Constructs a new instance of {@code ExecuteOrdersState} with the specified game context.
   *
   * @param p_gameContext the game context associated with this state
   */
  public ExecuteOrdersState(GameContext p_gameContext) {
    this.d_gameContext = p_gameContext;
  }

  /**
   * Accepts a view to render this state.
   *
   * @param p_view the game view used for rendering this state
   */
  @Override
  public void accept(GameView p_view) {
    p_view.render(this);
  }

  /**
   * Processes the game input in the ExecuteOrdersState and transitions to the
   * AssignReinforcementsState.
   *
   * <p>This method handles user input during the execution phase and immediately transitions the
   * game to the reinforcement assignment phase.
   *
   * @param p_input the input received from the player
   * @return a new instance of {@code AssignReinforcementsState} representing the next state of the
   *     game
   */
  @Override
  public GameState process(GameInput p_input) {
    for (Player l_player :
        GameplayContext.getInstance()
            .getPlayers()) { // TODO: Execute orders and consume reinforcements
      l_player.clearOrders();
    }

    d_gameContext.addMessage(
        "Execute orders phase is not yet unimplemented. Discarding all player orders...");

    return new PromptToContinueState(this, new AssignReinforcementsState());
  }

  /**
   * Returns the name of the current phase.
   *
   * @return a string representing the current phase.
   */
  @Override
  public String getPhase() {
    return "Execute Orders";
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
