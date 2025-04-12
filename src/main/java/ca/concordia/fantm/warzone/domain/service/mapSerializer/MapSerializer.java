package ca.concordia.fantm.warzone.domain.service.mapSerializer;

import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.exceptions.MapSerializationException;

/** Interface for serializing and deserializing game maps. */
public interface MapSerializer {
  /**
   * Serializes a GameMap object into a string representation.
   *
   * @param p_gameMap the GameMap object to serialize
   * @return a string representation of the GameMap
   */
  String serialize(GameMap p_gameMap);

  /**
   * Deserializes a string representation of a map into a GameMap object.
   *
   * @param p_mapContent the string content of the map file
   * @return a GameMap object representing the map
   * @throws MapSerializationException if the string representing the map content is invalid
   */
  GameMap deserialize(String p_mapContent) throws MapSerializationException;
}
