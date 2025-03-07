package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.commandfactory.LobbyCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.application.engine.GameView;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import java.util.Collection;

/**
 * Represent the lobby state of the game responsible for processing commands related to gameplayer
 * and assigncountries
 */
public class LobbyState extends CommandPromptState {

  /** The instance of {@link GameplayStorage} for managing player storage in a gameplay session. */
  private final GameplayStorage d_gameplayStorage;

  /**
   * Default constructor initializes with a {@link LobbyCommandFactory} and the singleton {@link
   * GameContext} instance.
   */
  public LobbyState() {
    this(GameplayContext.getInstance());
  }

  /**
   * Creates a LobbyState with the specified GameplayStorage.
   *
   * @param p_gameplayStorage the gameplay storage to use
   */
  public LobbyState(GameplayStorage p_gameplayStorage) {
    super(new LobbyCommandFactory(), GameContext.getInstance());
    this.d_gameplayStorage = p_gameplayStorage;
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
}
