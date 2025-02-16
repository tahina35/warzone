package ca.concordia.fantm.warzone.domain.contract;

import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.Player;

import java.util.Collection;

/**
 * Interface for managing player storage in a gameplay session.
 * This interface provides methods to add, remove, and retrieve players.
 */
public interface GameplayStorage {

    /**
     * Adds a player to the storage.
     *
     * @param p_player the player to be added.
     */
    void addPlayer(Player p_player);

    /**
     * Removes a player from the storage by their name.
     *
     * @param p_playerName the name of the player to be removed.
     */
    void removePlayer(String p_playerName);

    /**
     * Retrieves all players currently in the storage.
     *
     * @return a collection of players.
     */
    Collection<Player> getPlayers();

    /**
     * Checks if a player with the given name has already been added.
     *
     * @param p_playerName the name of the player to check.
     * @return {@code true} if the player is already added, {@code false} otherwise.
     */
    boolean containsPlayer(String p_playerName);

    /**
     * return the current active of the game
     *
     * @return the active map of the game
     */
    GameMap getGameMap();
}
