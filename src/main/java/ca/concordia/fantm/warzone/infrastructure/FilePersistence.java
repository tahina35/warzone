package ca.concordia.fantm.warzone.infrastructure;

import ca.concordia.fantm.warzone.application.engine.GameMemento;
import ca.concordia.fantm.warzone.application.persistence.GameSaveManager;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Handles saving and loading game state using binary serialization. */
public class FilePersistence implements GameSaveManager {

  /** The base folder where saved game files are stored. */
  public static final String SAVED_GAMES_BASE_FOLDER = "FANTM/Warzone/saved-games";

  /** Constructs an instance of {@link FilePersistence}. */
  public FilePersistence() {}

  /**
   * Saves the given game state (GameMemento) to a binary file.
   *
   * @param p_memento The game state to be saved.
   * @param p_filePath The name of the file where the game state will be stored.
   * @throws IOException If an error occurs while writing to the file.
   */
  public void saveGame(GameMemento p_memento, String p_filePath) throws IOException {
    Path l_filePath = getFilePath(p_filePath);
    Files.createDirectories(l_filePath.getParent());

    try (ObjectOutputStream l_oos =
        new ObjectOutputStream(new FileOutputStream(l_filePath.toString()))) {
      // Write the GameMemento object to the file
      l_oos.writeObject(p_memento);
    }
  }

  /**
   * Loads a previously saved game state (GameMemento) from a binary file.
   *
   * @param p_filePath The name of the file to load.
   * @return The restored GameMemento object.
   * @throws IOException If the file cannot be found or read.
   * @throws ClassNotFoundException If the saved file contains an unknown class.
   */
  public GameMemento loadGame(String p_filePath) throws IOException, ClassNotFoundException {
    Path l_filePath = getFilePath(p_filePath);
    if (!Files.exists(l_filePath)) {
      throw new IOException("File not found: " + l_filePath);
    }

    try (ObjectInputStream l_ois =
        new ObjectInputStream(new FileInputStream(l_filePath.toString()))) {
      return (GameMemento) l_ois.readObject();
    }
  }

  /**
   * Constructs the full file path for a given save file name.
   *
   * @param p_fileName The name of the save file.
   * @return The full path to the save file.
   */
  private Path getFilePath(String p_fileName) {
    return Paths.get(System.getProperty("user.home"), SAVED_GAMES_BASE_FOLDER, p_fileName);
  }
}
