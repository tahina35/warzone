package ca.concordia.fantm.warzone.domain.service;

import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.exceptions.DomainLayerException;

import java.util.*;

/**
 * Service class for managing gameplay-related operations.
 * This service provides functionality for adding and removing players,
 * retrieving players, and assigning countries to players.
 */
public class GameplayService {

    private final GameplayStorage d_gameplayStorage;

    /**
     * Constructs a new GameplayService with the provided gameplay storage.
     *
     * @param p_gameplayStorage the storage mechanism for managing players.
     */
    public GameplayService(GameplayStorage p_gameplayStorage) {
        this.d_gameplayStorage = p_gameplayStorage;
    }

    /**
     * Adds a new player to the game.
     *
     * @param p_player the player to be added.
     * @throws DomainLayerException if the player is already added.
     */
    public void addPlayer(Player p_player) throws DomainLayerException
    {
        if(d_gameplayStorage.playerAlreadyAdded(p_player.getName()))
            throw new DomainLayerException("Player '" + p_player.getName() + "' has already been created.");

        d_gameplayStorage.addPlayer(p_player);
    }

    /**
     * Removes a player from the game.
     *
     * @param p_playerName the name of the player to be removed.
     * @throws DomainLayerException if the player does not exist.
     */
    public void removePlayer(String p_playerName) throws DomainLayerException
    {
        if(d_gameplayStorage.playerAlreadyAdded(p_playerName)) {
            d_gameplayStorage.removePlayer(p_playerName);
            return;
        }

        throw new DomainLayerException("Player '" + p_playerName + "' didn't exit.");
    }

    /**
     * Retrieves all players currently in the game.
     *
     * @return a collection of players.
     */
    public Collection<Player> getPlayers() {
        return d_gameplayStorage.getPlayers();
    }

    /**
     * Assigns countries to players in a round-robin manner.
     * Each country from the given continents is distributed evenly among players.
     *
     * @param p_continents the set of continents containing the countries to be assigned.
     * @throws DomainLayerException if there are fewer than two players.
     */
    public Collection<Player> assignCountries(Set<Continent> p_continents)
            throws DomainLayerException
    {
        var l_players = new ArrayList<>(d_gameplayStorage.getPlayers());
        if(l_players.size() < 2)
            throw new DomainLayerException("We should at least have two players in the game.");

        for (var l_player : l_players) l_player.clearCountries();

        List<Country> l_allCountries = new ArrayList<>();

        for (Continent l_continent : p_continents) {
            l_allCountries.addAll(l_continent.getCountries());
        }

        Collections.shuffle(l_allCountries, new Random());

        int l_playerIndex = 0;
        int l_numPlayers = l_players.size();

        for (Country l_country : l_allCountries) {
            Player l_player = l_players.get(l_playerIndex);
            l_player.addCountry(l_country);

            l_playerIndex = (l_playerIndex + 1) % l_numPlayers;
        }

        return Collections.unmodifiableCollection(l_players);
    }
}
