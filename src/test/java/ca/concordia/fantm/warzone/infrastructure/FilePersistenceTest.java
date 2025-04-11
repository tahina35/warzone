package ca.concordia.fantm.warzone.infrastructure;

import static org.junit.jupiter.api.Assertions.*;

import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.application.engine.GameMemento;
import ca.concordia.fantm.warzone.application.state.AssignReinforcementsState;
import ca.concordia.fantm.warzone.application.state.GameState;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests for {@link FilePersistence} methods. */
public class FilePersistenceTest {

  /** an instance of {@link FilePersistence}. */
  private FilePersistence d_filePersistence;

  /** Constructs an instance of {@link FilePersistenceTest}. */
  public FilePersistenceTest() {}

  /** Initializes the FilePersistence object before each test. */
  @BeforeEach
  public void setUp() {
    d_filePersistence = new FilePersistence();
  }

  /**
   * Tests that a game can be saved correctly to a file. It verifies that the file is created and
   * contains the expected game state.
   *
   * @throws IOException if file cannot be accessed.
   */
  @Test
  public void testSaveGame() throws IOException {
    // Arrange: Create a GameMemento object
    GameMemento l_memento = new GameMemento(GameState.initial(), GameplayContext.getInstance());
    String l_filePath = "testGameSave.dat";

    // Act: Save the game state to a file
    d_filePersistence.saveGame(l_memento, l_filePath);

    // Assert: Verify that the file exists and is not empty
    Path l_path =
        Paths.get(
            System.getProperty("user.home"), FilePersistence.SAVED_GAMES_BASE_FOLDER, l_filePath);
    assertTrue(Files.exists(l_path), "File should exist after saving the game.");
    assertTrue(Files.size(l_path) > 0, "File should not be empty.");

    // Clean up: Delete the file after the test
    Files.delete(l_path);
  }

  /**
   * Tests that a game can be loaded correctly from a saved file. It checks that the game state is
   * restored properly.
   *
   * @throws IOException if file cannot be accessed.
   * @throws ClassNotFoundException If the saved file contains an unknown class.
   */
  @Test
  public void testLoadGame() throws IOException, ClassNotFoundException {
    // Arrange: Create a GameMemento and save it to a file
    GameMemento l_memento =
        new GameMemento(new AssignReinforcementsState(), GameplayContext.getInstance());
    String l_filePath = "testGameSave.dat";
    d_filePersistence.saveGame(l_memento, l_filePath);

    // Act: Load the saved game state from the file
    GameMemento l_loadedMemento = d_filePersistence.loadGame(l_filePath);

    // Assert: Verify that the loaded game state is not null and matches the saved one
    assertNotNull(l_loadedMemento, "Loaded memento should not be null.");
    assertEquals(
        l_memento.getCurrentState().getClass(),
        l_loadedMemento.getCurrentState().getClass(),
        "Current state should match.");

    // Clean up: Delete the file after the test
    Path l_path =
        Paths.get(
            System.getProperty("user.home"), FilePersistence.SAVED_GAMES_BASE_FOLDER, l_filePath);
    Files.delete(l_path);
  }

  /**
   * Tests that attempting to load a non-existent game throws an IOException. It ensures proper
   * handling of missing files during loading.
   */
  @Test
  public void testLoadGameFileNotFound() {
    // Arrange: Provide a file path for a non-existent file
    String l_filePath = "nonExistentGame.dat";

    // Act & Assert: Verify that an IOException is thrown when trying to load a non-existent file
    assertThrows(
        IOException.class,
        () -> d_filePersistence.loadGame(l_filePath),
        "Loading a non-existent game should throw IOException.");
  }
}
