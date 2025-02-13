package ca.concordia.fantm.warzone.domain.contract;

import ca.concordia.fantm.warzone.domain.Player;

import java.util.Collection;

public interface GameplayStorage {

    void addPlayer(Player p_player);

    void removePlayer(String p_playerName);

    Collection<Player> getPlayers();

    boolean playerAlreadyAdded(String p_playerName);

}
