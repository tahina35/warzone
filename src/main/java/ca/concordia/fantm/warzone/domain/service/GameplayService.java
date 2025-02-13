package ca.concordia.fantm.warzone.domain.service;

import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.exceptions.GameplayerException;

import java.util.Collection;

public class GameplayService {

    private final GameplayStorage d_gameplayStorage;

    public GameplayService(GameplayStorage p_gameplayStorage) {
        this.d_gameplayStorage = p_gameplayStorage;
    }

    public void addPlayer(Player p_player) throws GameplayerException
    {
        if(d_gameplayStorage.playerAlreadyAdded(p_player.getName()))
            throw new GameplayerException("Player '" + p_player.getName() + "' has already been created.");

        d_gameplayStorage.addPlayer(p_player);
    }

    public void removePlayer(String p_playerName) throws GameplayerException
    {
        if(d_gameplayStorage.playerAlreadyAdded(p_playerName)) {
            d_gameplayStorage.removePlayer(p_playerName);
            return;
        }

        throw new GameplayerException("Player '" + p_playerName + "' didn't exit.");
    }

    public Collection<Player> getPlayers() {
        return d_gameplayStorage.getPlayers();
    }
}
