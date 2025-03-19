package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.command.AbstractCommand;
import ca.concordia.fantm.warzone.application.command.InvalidCommandException;
import ca.concordia.fantm.warzone.application.commandfactory.AbstractCommandFactory;
import ca.concordia.fantm.warzone.application.commandfactory.LobbyCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.application.engine.GameInput;
import ca.concordia.fantm.warzone.application.engine.GameView;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import java.util.Collection;

/**
 * Represent the lobby state of the game responsible for processing commands related to gameplayer
 * and assigncountries
 */
public class LobbyState extends GameState implements MapDisplayable {

  /** The instance of {@link GameplayStorage} for managing player storage in a gameplay session. */
  private final GameplayStorage d_gameplayStorage;

  /** The factory responsible for creating command instances. */
  protected final AbstractCommandFactory d_commandFactory;

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /** Flag indicating whether map should be displayed */
  private boolean d_mapDisplayFlag;

  /** Constructs a LobbyState with default parameters */
  public LobbyState() {
    this(GameplayContext.getInstance(), new LobbyCommandFactory(), GameContext.getInstance());
  }

  /**
   * Constructs a LobbyState with the specified components.
   *
   * @param p_gameplayStorage the gameplay storage to use
   * @param p_commandFactory the command factory to use
   * @param p_gameContext the game context to use
   */
  public LobbyState(
      GameplayStorage p_gameplayStorage,
      AbstractCommandFactory p_commandFactory,
      GameContext p_gameContext) {
    super();
    this.d_gameplayStorage = p_gameplayStorage;
    this.d_gameContext = p_gameContext;
    this.d_commandFactory = p_commandFactory;
    this.d_mapDisplayFlag = false;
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
   * Processes user input and executes the corresponding command.
   *
   * @param p_input The input received from the player.
   * @return The next state of the game based on the executed command.
   */
  @Override
  public GameState process(GameInput p_input) {
    AbstractCommand l_command;
    try {
      l_command = d_commandFactory.createCommand(p_input.getCommand());
    } catch (InvalidCommandException e) {
      d_gameContext.addError(e.getMessage());
      return this;
    }
    return l_command.execute(this);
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

  /**
   * Returns the current phase of the game.
   *
   * @return A string representing the current phase.
   */
  @Override
  public String getPhase() {
    return "Lobby";
  }

  /**
   * Retrieves the collection of players in the game.
   *
   * @return A collection of players.
   */
  public Collection<Player> getPlayers() {
    return this.d_gameplayStorage.getPlayers();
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
