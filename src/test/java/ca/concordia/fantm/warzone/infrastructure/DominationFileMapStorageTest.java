package ca.concordia.fantm.warzone.infrastructure;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ca.concordia.fantm.warzone.application.context.MapEditorContext;
import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.application.storage.MapStorageException;
import ca.concordia.fantm.warzone.application.storage.NoSuchMapException;
import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.exceptions.InvalidMapException;
import ca.concordia.fantm.warzone.domain.exceptions.MapSerializationException;
import ca.concordia.fantm.warzone.domain.service.DominationMapSerializer;
import ca.concordia.fantm.warzone.domain.service.ValidateMapService;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DominationFileMapStorageTest {

  @Mock private MapEditorContext d_mapEditorContextMock;

  @Mock private DominationMapSerializer d_dominationMapSerializer;

  @Mock private ValidateMapService d_validateMapServiceMock;

  private MapStorage d_mapStorage;

  @BeforeEach
  void setUp() {
    d_mapStorage =
        new DominationFileMapStorage(
            d_dominationMapSerializer, d_mapEditorContextMock, d_validateMapServiceMock);
  }

  @Test
  void testLoad_Successful()
      throws MapStorageException, MapSerializationException, InvalidMapException {
    String l_mapContent = "map content";
    try (MockedStatic<Files> l_mockedFiles = Mockito.mockStatic(Files.class)) {
      l_mockedFiles
          .when(() -> Files.readString(Mockito.any(Path.class), Mockito.any()))
          .thenReturn(l_mapContent);

      GameMap l_map = createGameMap();
      when(d_dominationMapSerializer.deserialize(l_mapContent)).thenReturn(l_map);
      doNothing().when(d_validateMapServiceMock).validate(l_map);

      GameMap l_gameMap = d_mapStorage.load("testvalidmap.map");
      assertThat(l_gameMap, is(l_map));
      assertThat(l_gameMap.getContinents().size(), is(2));
      assertThat(l_gameMap.getCountry("France").getNeighbors().size(), is(3));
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

  @Test
  void testSave_Successful() throws IOException, MapStorageException, InvalidMapException {
    String l_fileName = "testsavemap.map";
    String l_mapContent = "map content";

    GameMap l_map = mock(GameMap.class);
    when(d_mapEditorContextMock.getMap()).thenReturn(l_map);
    when(d_dominationMapSerializer.serialize(any(GameMap.class))).thenReturn(l_mapContent);
    doNothing().when(d_validateMapServiceMock).validate(l_map);

    Path l_filePath =
        Paths.get(
            System.getProperty("user.home"), DominationFileMapStorage.MAPS_BASE_FOLDER, l_fileName);

    d_mapStorage.save(l_fileName);

    assertThat(Files.readString(l_filePath), is(l_mapContent));
    Files.delete(l_filePath);
  }

  @Test
  void testSave_ThrowMapStorageException() throws IOException, MapStorageException {
    String l_fileName = "test.map";
    String l_mapContent = "map content";
    GameMap l_gameMap = mock(GameMap.class);

    when(d_mapEditorContextMock.getMap()).thenReturn(l_gameMap);
    when(d_dominationMapSerializer.serialize(l_gameMap)).thenReturn(l_mapContent);

    try (MockedStatic<Files> l_mockedFiles = mockStatic(Files.class)) {
      l_mockedFiles.when(() -> Files.exists(any(Path.class))).thenReturn(false);

      l_mockedFiles
          .when(
              () ->
                  Files.writeString(
                      Paths.get(
                          System.getProperty("user.home"),
                          DominationFileMapStorage.MAPS_BASE_FOLDER,
                          l_fileName),
                      l_mapContent,
                      StandardCharsets.UTF_8))
          .thenThrow(new IOException("Simulated IO error"));

      assertThrows(MapStorageException.class, () -> d_mapStorage.save(l_fileName));
    }
  }

  private static GameMap createGameMap() {
    Continent l_northAmerica = new Continent("North_America", 5);

    Country l_greenland = new Country("Greenland");
    Country l_canada = new Country("Canada");
    Country l_usa = new Country("United_States_of_America");
    Country l_mexico = new Country("Mexico");

    l_greenland.addNeighbor(l_canada);
    l_canada.addNeighbor(l_usa);
    l_usa.addNeighbor(l_mexico);

    l_northAmerica.addCountry(l_greenland);
    l_northAmerica.addCountry(l_canada);
    l_northAmerica.addCountry(l_usa);
    l_northAmerica.addCountry(l_mexico);

    Continent l_europe = new Continent("Europe", 6);

    Country l_france = new Country("France");
    Country l_spain = new Country("Spain");
    Country l_germany = new Country("Germany");
    Country l_portugal = new Country("Portugal");
    Country l_uk = new Country("United_Kingdom");
    Country l_iceland = new Country("Iceland");

    l_portugal.addNeighbor(l_spain);
    l_spain.addNeighbor(l_france);
    l_france.addNeighbor(l_germany);
    l_france.addNeighbor(l_uk);
    l_uk.addNeighbor(l_iceland);

    l_europe.addCountry(l_portugal);
    l_europe.addCountry(l_spain);
    l_europe.addCountry(l_france);
    l_europe.addCountry(l_germany);
    l_europe.addCountry(l_uk);
    l_europe.addCountry(l_iceland);

    l_greenland.addNeighbor(l_iceland);

    GameMap l_gamemap = new GameMap();
    l_gamemap.addContinent(l_europe);
    l_gamemap.addContinent(l_northAmerica);

    return l_gamemap;
  }
}
