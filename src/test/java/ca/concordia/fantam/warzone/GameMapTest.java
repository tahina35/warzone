package ca.concordia.fantam.warzone;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

class GameMapTest {

  GameMap map;

  @BeforeEach
  void setup() {
    map = new GameMap();
  }

  @Disabled("TODO: Implement GameMap::getEdgeList so that this test passes.")
  @Test
  void testGetEdgeList() {
    Continent l_europe = createEurope();
    Continent l_northAmerica = createNorthAmerica();

    map.addContinent(l_europe);
    map.addContinent(l_northAmerica);

    // Rules for deterministic edge lists:
    // 1. Group edges by continent
    // 2. Order continents lexicographically
    // 3. Order edges within a continent lexicographically
    // 4. Order countries within an edge lexicographically
    // 5. Group cross-continent edges last
    String expected =
        """
        <Europe>:
        [France] —— [Germany]
        [France] —— [Spain]
        [France] —— [United_Kingdom]
        [Iceland] —— [United_Kingdom]
        [Portugal] —— [Spain]

        <North_America>:
        [Canada] —— [Greenland]
        [Canada] —— [United_States_of_America]
        [Mexico] —— [United_States_of_America]

        Cross-Continent:
        [Greenland] <North_America> —— [Iceland] <Europe>
        """;

    assertThat(map.getEdgeList(), is(expected));
  }

  private static Continent createNorthAmerica() {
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
    return l_northAmerica;
  }

  private static Continent createEurope() {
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
    return l_europe;
  }
}
