package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.command.AbstractCommand;
import ca.concordia.fantm.warzone.application.command.InvalidCommandException;
import ca.concordia.fantm.warzone.application.command.PlayerCommand;
import ca.concordia.fantm.warzone.application.commandfactory.AbstractCommandFactory;
import ca.concordia.fantm.warzone.application.commandfactory.IssueOrdersCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.application.engine.GameInput;
import ca.concordia.fantm.warzone.application.engine.GameView;
import ca.concordia.fantm.warzone.application.factory.ServiceFactory;
import ca.concordia.fantm.warzone.application.logger.LogEntryBuffer;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import java.util.*;

/**
 * Represents the state during which players issue their orders in the game.
 *
 * <p>This state is responsible for handling user input, processing commands, and managing the order
 * in which players take their turns.
 */
public class IssueOrdersState extends GameState implements MapDisplayable {

  /** The factory responsible for creating command instances. */
  private final AbstractCommandFactory d_commandFactory;

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /** The cycling iterator of players. */
  private final CyclingIterator<Player> d_playerRoundRobin;

  /** The player */
  private Player d_currentPlayer;

  /** Flag indicating whether map should be displayed */
  private boolean d_mapDisplayFlag;

  /** The logger for recording game events and actions. */
  private final LogEntryBuffer d_logger = LogEntryBuffer.getInstance();

  /**
   * Constructs an IssueOrdersState using the default command factory and the singleton game
   * context.
   */
  public IssueOrdersState() {
    this(new IssueOrdersCommandFactory(), GameContext.getInstance(), GameplayContext.getInstance());
  }

  /**
   * Constructs an IssueOrdersState with a specified command factory and game context.
   *
   * @param p_commandFactory the command factory used for processing game commands
   * @param p_gameContext the game context maintaining game state
   * @param p_gameplayStorage the gameplay storage
   */
  public IssueOrdersState(
      AbstractCommandFactory p_commandFactory,
      GameContext p_gameContext,
      GameplayStorage p_gameplayStorage) {
    super();
    this.d_commandFactory = p_commandFactory;
    this.d_gameContext = p_gameContext;
    this.d_playerRoundRobin = new CyclingIterator<>(p_gameplayStorage.getPlayers());
    this.d_currentPlayer = d_playerRoundRobin.next();
    this.d_mapDisplayFlag = false;
  }

  /**
   * Accepts a view to render this state.
   *
   * @param p_view the game view used for rendering this state
   */
  @Override
  public void accept(GameView p_view) {
    if (!ServiceFactory.getTournamentService().isTournamentActive()) {
      p_view.render(this);
    }
  }

  /**
   * Processes user input and executes the corresponding command.
   *
   * <p>If the input command is invalid, an error message is added to the game context. If there are
   * no more players, the state transitions to ExecuteOrdersState.
   *
   * @param p_input the input received from the player
   * @return the next state of the game based on the executed command, or this state if the command
   *     was invalid
   */
  @Override
  public GameState process(GameInput p_input) {
    if (d_currentPlayer == null) {
      return new ExecuteOrdersState();
    }

    if (d_currentPlayer.isHuman()) {
      AbstractCommand l_command;
      try {
        l_command = d_commandFactory.createCommand(p_input.getCommand());
      } catch (InvalidCommandException e) {
        d_gameContext.addError(e.getMessage());
        return this;
      }

      if ((l_command instanceof PlayerCommand l_playerCommand)) {
        l_playerCommand.setPlayer(d_currentPlayer);
      }

      return l_command.execute(this);
    }

    List<String> l_results = d_currentPlayer.performIssueOrder();
    for (String l_result : l_results) {
      d_logger.log(l_result, getPhase());
    }

    if (l_results.isEmpty()) {
      d_logger.log(d_currentPlayer.getName() + " ended their turn.", getPhase());
      removeCurrentPlayer(); // No actions performed indicates the computer is done
    }
    nextPlayer();
    return this;
  }

  /**
   * Removes the current player from the round-robin sequence.
   *
   * <p>This is typically called when a player has completed their turn.
   */
  public void removeCurrentPlayer() {
    d_playerRoundRobin.remove();
  }

  /** Advances the turn to the next player in the round-robin sequence. */
  public void nextPlayer() {
    this.d_currentPlayer = d_playerRoundRobin.next();
  }

  /**
   * Retrieves the current player whose turn it is.
   *
   * @return the current {@code Player}
   */
  public Player getCurrentPlayer() {
    return d_currentPlayer;
  }

  /**
   * Retrieves the list of players participating in the game.
   *
   * @return a list of players
   */
  public List<Player> getPlayers() {
    return d_playerRoundRobin.getOriginalList();
  }

  /**
   * Determines whether the specified player has ended their round.
   *
   * <p>A player is considered to have ended their round if they are no longer active in the
   * round-robin.
   *
   * @param p_player the player to check
   * @return {@code true} if the player has ended their round; {@code false} otherwise
   */
  public boolean hasEndedRound(Player p_player) {
    return !d_playerRoundRobin.isActive(p_player);
  }

  /**
   * Returns the name of the current phase.
   *
   * @return a string representing the current phase.
   */
  @Override
  public String getPhase() {
    return "Issue Orders";
  }

  /**
   * Returns command syntax descriptions for commands bound to this state.
   *
   * @return an empty list
   */
  @Override
  public Collection<String> getCommandSyntaxDescriptions() {
    return this.d_commandFactory.getCommandSyntaxDescriptions();
  }

  /** Enables the map display flag. */
  public void setMapDisplayFlag() {
    d_mapDisplayFlag = true;
  }

  /**
   * Retrieves and resets the map display flag.
   *
   * @return the previous flag state.
   */
  public boolean consumeMapDisplayFlag() {
    boolean l_temp = d_mapDisplayFlag;
    d_mapDisplayFlag = false;
    return l_temp;
  }
}
