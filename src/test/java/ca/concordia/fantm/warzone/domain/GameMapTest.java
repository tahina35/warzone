package ca.concordia.fantm.warzone.domain;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Unit tests for the GameMap class. */
class GameMapTest {

  GameMap map;

  /** Initializes an empty GameMap before each test. */
  @BeforeEach
  void setup() {
    map = new GameMap();
  }

  /** Tests whether the getEdgeList method correctly returns the expected map connections. */
  @Test
  void testGetEdgeList() {
    map = createGameMap();

    String expected =
        """
        <Europe>:
        [France] -- [Germany]
        [France] -- [Spain]
        [France] -- [United_Kingdom]
        [Iceland] -- [United_Kingdom]
        [Portugal] -- [Spain]

        <North_America>:
        [Canada] -- [Greenland]
        [Canada] -- [United_States_of_America]
        [Mexico] -- [United_States_of_America]

        Cross-Continent:
        [Greenland] <North_America> -- [Iceland] <Europe>""";

    assertThat(map.getEdgeList(), is(expected));
  }

  /** Tests whether removing a country updates its neighboring connections correctly. */
  @Test
  void testRemoveCountry_ShouldRemoveCountryAndUpdateNeighbors() {
    map = createGameMap();
    boolean removed = map.removeCountry("France");

    assertThat(removed, is(true));
    assertThat(map.getCountry("France"), is((Country) null));
    assertThat(
        map.getCountry("Spain").getNeighbors().contains(map.getCountry("France")), is(false));
  }

  /** Tests whether attempting to remove a nonexistent country returns false. */
  @Test
  void testRemoveCountry_ShouldReturnFalseWhenCountryNotFound() {
    map = createGameMap();
    boolean removed = map.removeCountry("Atlantis");

    assertThat(removed, is(false));
  }

  /** Tests whether removing a continent also removes all its associated countries. */
  @Test
  void testRemoveContinent_ShouldRemoveContinentAndAllCountries() {
    map = createGameMap();
    boolean removed = map.removeContinent("Europe");

    assertThat(removed, is(true));
    assertThat(map.getContinent("Europe"), is((Continent) null));
    assertThat(map.getCountry("France"), is((Country) null));
    assertThat(map.getCountry("Spain"), is((Country) null));
  }

  /** Tests whether attempting to remove a nonexistent continent returns false. */
  @Test
  void testRemoveContinent_ShouldReturnFalseWhenContinentNotFound() {
    map = createGameMap();
    boolean removed = map.removeContinent("Atlantis");

    assertThat(removed, is(false));
  }

  /**
   * Creates a sample GameMap with predefined continents and countries.
   *
   * @return A populated GameMap instance.
   */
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
