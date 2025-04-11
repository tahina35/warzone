package ca.concordia.fantm.warzone.application.persistence;

import ca.concordia.fantm.warzone.application.engine.GameMemento;
import java.io.IOException;

/** Interface defining methods for saving and loading game state. */
public interface GameSaveManager {
  /**
   * Saves the given game state (GameMemento) to a file.
   *
   * @param p_memento The game state to be saved.
   * @param p_filePath The file path where the game state should be stored.
   * @throws IOException If an error occurs while writing to the file.
   */
  void saveGame(GameMemento p_memento, String p_filePath) throws IOException;

  /**
   * Loads a previously saved game state (GameMemento) from a file.
   *
   * @param p_filePath The file path from which the game state should be loaded.
   * @return The restored GameMemento object.
   * @throws IOException If an error occurs while reading the file.
   * @throws ClassNotFoundException If the saved file contains an unknown class.
   */
  GameMemento loadGame(String p_filePath) throws IOException, ClassNotFoundException;
}
