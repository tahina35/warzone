package ca.concordia.fantm.warzone.domain.service;

import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.exceptions.MapSerializationException;

/**
 * Implementation of {@link MapSerializer} that deserialize a game map from a file in the Conquest
 * format.
 */
public class ConquestMapSerializer implements MapSerializer {

    @Override
    public String serialize(GameMap p_gameMap) {
        return "";
    }

    @Override
    public GameMap deserialize(String p_mapContent) throws MapSerializationException {
        return null;
    }
}
