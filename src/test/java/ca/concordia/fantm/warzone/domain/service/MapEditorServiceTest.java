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

/** Unit tests for {@link MapEditorService}. */
@ExtendWith(MockitoExtension.class)
class MapEditorServiceTest {

  @Mock private MapEditorContext d_mapEditorContextMock;
  @Mock private GameMap d_gameMapMock;

  private MapEditorService d_mapEditorService;

  @BeforeEach
  void setUp() {
    when(d_mapEditorContextMock.getMap()).thenReturn(d_gameMapMock);
    d_mapEditorService = new MapEditorService(d_mapEditorContextMock);
  }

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

  @Test
  void addContinent_ShouldThrowException_WhenContinentExists() {
    when(d_gameMapMock.getContinent("Europe")).thenReturn(mock(Continent.class));

    assertThrows(MapEditorException.class, () -> d_mapEditorService.addContinent("Europe", 3));
  }

  @Test
  void removeContinent_ShouldRemoveContinent_WhenExists() throws MapEditorException {
    when(d_gameMapMock.removeContinent("Africa")).thenReturn(true);

    d_mapEditorService.removeContinent("Africa");

    verify(d_gameMapMock).removeContinent(argThat(name -> name.equals("Africa")));
  }

  @Test
  void removeContinent_ShouldThrowException_WhenNotExists() {
    when(d_gameMapMock.removeContinent("South America")).thenReturn(false);

    assertThrows(
        MapEditorException.class, () -> d_mapEditorService.removeContinent("South America"));
  }

  @Test
  void addCountry_ShouldAddCountry_WhenContinentExists() throws MapEditorException {
    Continent l_mockContinent = mock(Continent.class);
    when(d_gameMapMock.getContinent("Europe")).thenReturn(l_mockContinent);

    d_mapEditorService.addCountry("France", "Europe");

    verify(l_mockContinent).addCountry(argThat(country -> country.getName().equals("France")));
  }

  @Test
  void addCountry_ShouldThrowException_WhenContinentNotExists() {
    when(d_gameMapMock.getContinent("Europe")).thenReturn(null);

    assertThrows(
        MapEditorException.class, () -> d_mapEditorService.addCountry("Germany", "Europe"));
  }

  @Test
  void removeCountry_ShouldRemoveCountry_WhenExists() throws MapEditorException {
    when(d_gameMapMock.removeCountry("Germany")).thenReturn(true);

    d_mapEditorService.removeCountry("Germany");

    verify(d_gameMapMock).removeCountry(argThat(name -> name.equals("Germany")));
  }

  @Test
  void removeCountry_ShouldThrowException_WhenNotExists() {
    when(d_gameMapMock.removeCountry("Spain")).thenReturn(false);

    assertThrows(MapEditorException.class, () -> d_mapEditorService.removeCountry("Spain"));
  }

  @Test
  void addNeighbor_ShouldAddNeighbor_WhenBothCountriesExist() throws MapEditorException {
    Country l_countryMock = mock(Country.class);
    Country l_NeighborMock = mock(Country.class);

    when(d_gameMapMock.getCountry("USA")).thenReturn(l_countryMock);
    when(d_gameMapMock.getCountry("Canada")).thenReturn(l_NeighborMock);

    d_mapEditorService.addNeighbor("USA", "Canada");

    verify(l_countryMock).addNeighbor(argThat(neighbor -> neighbor == l_NeighborMock));
  }

  @Test
  void addNeighbor_ShouldThrowException_WhenOneOrBothCountriesNotExist() {
    when(d_gameMapMock.getCountry("USA")).thenReturn(null);

    assertThrows(MapEditorException.class, () -> d_mapEditorService.addNeighbor("USA", "Mexico"));
  }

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

  @Test
  void removeNeighbor_ShouldThrowException_WhenOneOrBothCountriesNotExist() {
    when(d_gameMapMock.getCountry("Japan")).thenReturn(null);

    assertThrows(
        MapEditorException.class, () -> d_mapEditorService.removeNeighbor("Japan", "China"));
  }
}
