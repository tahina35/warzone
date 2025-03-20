package ca.concordia.fantm.warzone.domain.service;

import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.domain.Card;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/** Service responsible for managing the cards awarded to players. */
public class CardsService {

  /** The abstraction for managing player storage in a gameplay session */
  private final GameplayStorage d_gameplayStorage;

  /** Default constructor that initializes the service using the default gameplay context. */
  public CardsService() {
    this(GameplayContext.getInstance());
  }

  /**
   * Constructs a new CardsService with the provided gameplay storage.
   *
   * @param p_gameplayStorage the storage mechanism for managing players.
   */
  public CardsService(GameplayStorage p_gameplayStorage) {
    this.d_gameplayStorage = p_gameplayStorage;
  }

  /**
   * Awards a random card to players if they have conquered any country in the recent turn
   *
   * @return An unmodifiable set of messages to be displayed
   */
  public Collection<String> awardCards() {

    List<String> l_reinforcementMessage = new ArrayList<String>();
    Collection<Player> l_players = d_gameplayStorage.getPlayers();

    Card card;
    for (Player l_player : l_players) {
      card = l_player.grantCardIfConquered();
      if (card != null)
        l_reinforcementMessage.add(
            String.format("%s was awarded a %s card.", l_player.getName(), card.getType()));
    }

    return Collections.unmodifiableCollection(l_reinforcementMessage);
  }
}
