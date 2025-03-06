package ca.concordia.fantm.warzone.domain.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

import ca.concordia.fantm.warzone.application.context.MapEditorContext;
import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.exceptions.MapEditorException;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for the {@link MapEditorService} class. Ensures proper functionality of map
 * modifications, including adding and removing continents, countries, and neighbors.
 */
@ExtendWith(MockitoExtension.class)
class MapEditorServiceTest {

  /** Mocked instance of {@link MapEditorContext}. */
  @Mock private MapEditorContext d_mapEditorContextMock;

  /** Mocked instance of {@link GameMap}. */
  @Mock private GameMap d_gameMapMock;

  /** Instance of {@link MapEditorService} under test. */
  private MapEditorService d_mapEditorService;

  /** Sets up the test environment before each test case. */
  @BeforeEach
  void setUp() {
    when(d_mapEditorContextMock.getMap()).thenReturn(d_gameMapMock);
    d_mapEditorService = new MapEditorService(d_mapEditorContextMock);
  }

  /**
   * Tests that a continent is added successfully when it does not already exist.
   *
   * @throws MapEditorException if adding the continent fails
   */
  @Test
  void addContinent_ShouldAddContinent_WhenNotExists() throws MapEditorException {
    String l_continentName = "Asia";
    int l_reinforcementValue = 5;

    when(d_gameMapMock.getContinent(l_continentName)).thenReturn(null);

    d_mapEditorService.addContinent(l_continentName, l_reinforcementValue);

    verify(d_gameMapMock)
        .addContinent(
            argThat(
                continent ->
                    continent.getName().equals(l_continentName)
                        && continent.getReinforcementValue() == l_reinforcementValue));
  }

  /** Tests that an exception is thrown when attempting to add an already existing continent. */
  @Test
  void addContinent_ShouldThrowException_WhenContinentExists() {
    when(d_gameMapMock.getContinent("Europe")).thenReturn(mock(Continent.class));

    assertThrows(MapEditorException.class, () -> d_mapEditorService.addContinent("Europe", 3));
  }

  /**
   * Tests that a continent is removed successfully when it exists.
   *
   * @throws MapEditorException if removing the continent fails
   */
  @Test
  void removeContinent_ShouldRemoveContinent_WhenExists() throws MapEditorException {
    when(d_gameMapMock.removeContinent("Africa")).thenReturn(true);

    d_mapEditorService.removeContinent("Africa");

    verify(d_gameMapMock).removeContinent(argThat(name -> name.equals("Africa")));
  }

  /** Tests that an exception is thrown when attempting to remove a non-existing continent. */
  @Test
  void removeContinent_ShouldThrowException_WhenNotExists() {
    when(d_gameMapMock.removeContinent("South America")).thenReturn(false);

    assertThrows(
        MapEditorException.class, () -> d_mapEditorService.removeContinent("South America"));
  }

  /**
   * Tests that a country is added successfully when its continent exists.
   *
   * @throws MapEditorException if adding the country fails
   */
  @Test
  void addCountry_ShouldAddCountry_WhenContinentExists() throws MapEditorException {
    Continent l_mockContinent = mock(Continent.class);
    when(d_gameMapMock.getContinent("Europe")).thenReturn(l_mockContinent);

    d_mapEditorService.addCountry("France", "Europe");

    verify(l_mockContinent).addCountry(argThat(country -> country.getName().equals("France")));
  }

  /**
   * Tests that an exception is thrown when attempting to add a country to a non-existing continent.
   */
  @Test
  void addCountry_ShouldThrowException_WhenContinentNotExists() {
    when(d_gameMapMock.getContinent("Europe")).thenReturn(null);

    assertThrows(
        MapEditorException.class, () -> d_mapEditorService.addCountry("Germany", "Europe"));
  }

  /**
   * Tests that a country is removed successfully when it exists.
   *
   * @throws MapEditorException if removing the country fails
   */
  @Test
  void removeCountry_ShouldRemoveCountry_WhenExists() throws MapEditorException {
    when(d_gameMapMock.removeCountry("Germany")).thenReturn(true);

    d_mapEditorService.removeCountry("Germany");

    verify(d_gameMapMock).removeCountry(argThat(name -> name.equals("Germany")));
  }

  /** Tests that an exception is thrown when attempting to remove a non-existing country. */
  @Test
  void removeCountry_ShouldThrowException_WhenNotExists() {
    when(d_gameMapMock.removeCountry("Spain")).thenReturn(false);

    assertThrows(MapEditorException.class, () -> d_mapEditorService.removeCountry("Spain"));
  }

  /**
   * Tests that a neighbor is added successfully when both countries exist.
   *
   * @throws MapEditorException if adding the neighbor fails
   */
  @Test
  void addNeighbor_ShouldAddNeighbor_WhenBothCountriesExist() throws MapEditorException {
    Country l_countryMock = mock(Country.class);
    Country l_NeighborMock = mock(Country.class);

    when(d_gameMapMock.getCountry("USA")).thenReturn(l_countryMock);
    when(d_gameMapMock.getCountry("Canada")).thenReturn(l_NeighborMock);

    d_mapEditorService.addNeighbor("USA", "Canada");

    verify(l_countryMock).addNeighbor(argThat(neighbor -> neighbor == l_NeighborMock));
  }

  /**
   * Tests that an exception is thrown when attempting to add a neighbor but one or both countries
   * do not exist.
   */
  @Test
  void addNeighbor_ShouldThrowException_WhenOneOrBothCountriesNotExist() {
    when(d_gameMapMock.getCountry("USA")).thenReturn(null);

    assertThrows(MapEditorException.class, () -> d_mapEditorService.addNeighbor("USA", "Mexico"));
  }

  /**
   * Tests that a neighbor is removed successfully when both countries exist.
   *
   * @throws MapEditorException if removing the neighbor fails
   */
  @Test
  void removeNeighbor_ShouldRemoveNeighbor_WhenBothCountriesExist() throws MapEditorException {
    Country l_countryMock = mock(Country.class);
    Country l_neighborMock = mock(Country.class);

    when(d_gameMapMock.getCountry("Brazil")).thenReturn(l_countryMock);
    when(d_gameMapMock.getCountry("Argentina")).thenReturn(l_neighborMock);
    when(l_countryMock.getNeighbors()).thenReturn(Set.of(l_neighborMock));

    d_mapEditorService.removeNeighbor("Brazil", "Argentina");

    verify(l_countryMock).removeNeighbor(argThat(neighbor -> neighbor == l_neighborMock));
  }

  /**
   * Tests that an exception is thrown when attempting to remove a neighbor but one or both
   * countries do not exist.
   */
  @Test
  void removeNeighbor_ShouldThrowException_WhenOneOrBothCountriesNotExist() {
    when(d_gameMapMock.getCountry("Japan")).thenReturn(null);

    assertThrows(
        MapEditorException.class, () -> d_mapEditorService.removeNeighbor("Japan", "China"));
  }
}
