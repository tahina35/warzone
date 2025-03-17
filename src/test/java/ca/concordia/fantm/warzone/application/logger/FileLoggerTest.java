package ca.concordia.fantm.warzone.application.logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

import ca.concordia.fantm.warzone.application.context.GameContext;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileLoggerTest {

  /** an instance of {@link FileLogger}. */
  private FileLogger d_fileLogger;

  /** Mocked instance of {@link GameContext}. */
  @Mock private GameContext d_gameContextMock;

  /** Temporary directory for testing. */
  @TempDir Path tempDir;

  /**
   * Sets up the test environment before each test case execution. Initializes {@link FileLogger}
   * and sets up the mocked {@link GameContext} instance.
   */
  @BeforeEach
  void setUp() {
    try (MockedStatic<GameContext> l_mockedStatic = Mockito.mockStatic(GameContext.class)) {

      l_mockedStatic.when(GameContext::getInstance).thenReturn(d_gameContextMock);
      System.setProperty("user.home", tempDir.toString());

      d_fileLogger = new FileLogger();
    }
  }

  /**
   * Tests the update method of {@link FileLogger}.
   *
   * @throws IOException if an I/O error occurs while deleting the log directory.
   */
  @Test
  void TestUpdateSuccessful() throws IOException {
    List<String> l_entries = List.of("Test log entry");
    d_fileLogger.update(l_entries);

    Path l_logDir = tempDir.resolve(FileLogger.BASE_FOLDER);
    Path l_createdLogFile =
        Files.list(l_logDir)
            .filter(path -> path.toString().endsWith(".log"))
            .findFirst()
            .orElse(null);

    assertNotNull(l_createdLogFile, "Log file should be created.");
    String l_content = Files.readString(l_createdLogFile);
    assertTrue(l_content.contains("Test log entry"), "Log file should contain the test entry.");
  }

  /**
   * Tests that the {@link FileLogger} correctly throws an error message when an exception occurs
   * during logging.
   *
   * @throws NoSuchFieldException if the field {@code filePath} cannot be accessed.
   * @throws IllegalAccessException if the field {@code filePath} cannot be accessed.
   */
  @Test
  void testLogUpdateFailure() throws NoSuchFieldException, IllegalAccessException {

    // Use reflection to set an invalid file path
    Field filePathField = FileLogger.class.getDeclaredField("d_filePath");
    filePathField.setAccessible(true);
    filePathField.set(d_fileLogger, "/nonexistent/directory/file.log");

    // Create test log entries
    List<String> entries = List.of("Test log entry");

    d_fileLogger.update(entries);

    // Verify error message was added to game context
    verify(d_gameContextMock).addMessage("Failed to write to log file.");
  }

  /**
   * Cleans up the test environment after each test case execution. Deletes the log directory and
   * its contents.
   *
   * @throws IOException if an I/O error occurs while deleting the log directory.
   */
  @AfterEach
  void tearDown() throws IOException {
    // Clean up: Delete the log file after each test
    Path l_logDir = tempDir.resolve(FileLogger.BASE_FOLDER);
    if (Files.exists(l_logDir)) {
      Files.walk(l_logDir)
          .map(Path::toFile)
          .forEach(
              file -> {
                if (!file.isDirectory()) file.delete();
              });
    }
  }
}
