package ca.concordia.fantm.warzone.infrastructure;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.application.storage.MapStorageException;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.service.DominationMapSerializer;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DominationFileMapStorageTest {

  private MapStorage mapStorage;
  private static final String testMapsBaseFolder = "src/test/resources/maps";

  @BeforeEach
  void setUp() {
    mapStorage = new DominationFileMapStorage(new DominationMapSerializer());
  }

  @Test
  void testLoad_Successful() throws MapStorageException, IOException {
    Path filePath = Paths.get(testMapsBaseFolder, "testvalidmap.map");
    String testMapContent = Files.readString(filePath, StandardCharsets.UTF_8);
    try (MockedStatic<Files> mockedFiles = Mockito.mockStatic(Files.class)) {
      // Mock Files.readString to return the test file content
      mockedFiles
          .when(() -> Files.readString(Mockito.any(Path.class), Mockito.any()))
          .thenReturn(testMapContent);

      GameMap gameMap = mapStorage.load("testvalidmap");
      assertThat(gameMap.getContinents().size(), is(8));
      assertThat(gameMap.getCountry("Sonnborn-Varresbeck").getNeighbors().size(), is(7));
      assertThat(gameMap.getCountry("Friedrichsberg").getNeighbors().size(), is(5));
    }
  }

  @Test
  void testLoad_MapDoesNotExist() throws MapStorageException, IOException {
    try (MockedStatic<Files> mockedFiles = Mockito.mockStatic(Files.class)) {
      // Mock Files.readString to return the test file content
      mockedFiles
          .when(() -> Files.readString(Mockito.any(Path.class), Mockito.any()))
          .thenThrow(new NoSuchFileException("The map file does not exist"));

      GameMap gameMap = mapStorage.load("Europe");
      assertEquals("GameMap{continents=[]}", gameMap.toString());
    }
  }

  @Test
  void testLoad_ThrowMapStorageException() {
    try (MockedStatic<Files> mockedFiles = Mockito.mockStatic(Files.class)) {
      // Mock Files.readString to return the test file content
      mockedFiles
          .when(() -> Files.readString(Mockito.any(Path.class), Mockito.any()))
          .thenThrow(new IOException("Simulated IO error"));

      MapStorageException thrownException =
          assertThrows(MapStorageException.class, () -> mapStorage.load("test"));
      assertThat(
          thrownException.getMessage(),
          is("The map 'test.map' is invalid. cause : Simulated IO error"));
    }
  }
}
