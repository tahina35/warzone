package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.application.engine.GameInput;
import ca.concordia.fantm.warzone.application.engine.GameView;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import ca.concordia.fantm.warzone.domain.order.Order;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Represents the state in which players execute their orders.
 *
 * <p>In this state, the game processes the execution of orders previously issued by the players.
 */
public class ExecuteOrdersState extends GameState {

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  private final CyclingIterator<Player> d_playerRoundRobin;

  /** Constructs an ExecuteOrdersState using the default dependencies. */
  public ExecuteOrdersState() {
    this(GameContext.getInstance(), GameplayContext.getInstance());
  }

  /**
   * Constructs an IssueOrdersState with a specified dependencies.
   *
   * @param p_gameContext the game context maintaining game state
   * @param p_gameplayStorage the gameplay storage
   */
  public ExecuteOrdersState(GameContext p_gameContext, GameplayStorage p_gameplayStorage) {
    super();
    this.d_gameContext = p_gameContext;
    this.d_playerRoundRobin = new CyclingIterator<>(p_gameplayStorage.getPlayers());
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
    List<Order> l_orders = new ArrayList<>();

    Player l_player;
    while ((l_player = d_playerRoundRobin.next()) != null) {
      Order l_order = l_player.nextOrder();
      if (l_order == null) {
        d_playerRoundRobin.remove();
      } else {
        l_orders.add(l_order);
      }
    }

    List<String> l_logMessages = new ArrayList<>();
    for (Order l_order : l_orders) {
      try {
        List<String> l_outcomes = l_order.execute();
        for (String l_outcome : l_outcomes) {
          d_gameContext.addMessage(l_outcome);
        }

        l_logMessages.addAll(
                l_outcomes.stream()
                .map(l_outcome -> String.format("[%s] %s", getPhase(), l_outcome))
                .toList()
        ) ;
      } catch (OrderException e) {
        // Wrap the exception message with ANSI codes for bold red text and reset.
        String l_errorMessage = "\u001B[1;31m" + e.getMessage() + "\u001B[0m";
        d_gameContext.addMessage(l_errorMessage);
        l_logMessages.add(String.format("[%s Phase] %s", getPhase(), e.getMessage()));
      }
    }
    l_logMessages.add(System.lineSeparator());
    d_logger.log(l_logMessages);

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
