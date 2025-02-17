package ca.concordia.fantm.warzone.infrastructure;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.application.storage.MapStorageException;
import ca.concordia.fantm.warzone.application.storage.NoSuchMapException;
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

  private static final String TEST_MAPS_DIR = "src/test/resources/maps";

  private MapStorage d_mapStorage;

  @BeforeEach
  void setUp() {
    d_mapStorage = new DominationFileMapStorage(new DominationMapSerializer());
  }

  @Test
  void testLoad_Successful() throws MapStorageException, IOException {
    Path l_filePath = Paths.get(TEST_MAPS_DIR, "testvalidmap.map");
    String l_testMapContent = Files.readString(l_filePath, StandardCharsets.UTF_8);
    try (MockedStatic<Files> l_mockedFiles = Mockito.mockStatic(Files.class)) {
      l_mockedFiles
          .when(() -> Files.readString(Mockito.any(Path.class), Mockito.any()))
          .thenReturn(l_testMapContent);

      GameMap l_gameMap = d_mapStorage.load("testvalidmap.map");
      assertThat(l_gameMap.getContinents().size(), is(8));
      assertThat(l_gameMap.getCountry("Sonnborn-Varresbeck").getNeighbors().size(), is(7));
      assertThat(l_gameMap.getCountry("Friedrichsberg").getNeighbors().size(), is(5));
    }
  }

  @Test
  void testLoad_MapDoesNotExist() throws MapStorageException, IOException {
    try (MockedStatic<Files> l_mockedFiles = Mockito.mockStatic(Files.class)) {
      l_mockedFiles
          .when(() -> Files.readString(Mockito.any(Path.class), Mockito.any()))
          .thenThrow(new NoSuchFileException("The map file does not exist"));

      assertThrows(NoSuchMapException.class, () -> d_mapStorage.load("Europe.map"));
    }
  }

  @Test
  void testLoad_ThrowMapStorageException() {
    try (MockedStatic<Files> l_mockedFiles = Mockito.mockStatic(Files.class)) {
      l_mockedFiles
          .when(() -> Files.readString(Mockito.any(Path.class), Mockito.any()))
          .thenThrow(new IOException("Simulated IO error"));

      assertThrows(MapStorageException.class, () -> d_mapStorage.load("test.map"));
    }
  }
}
