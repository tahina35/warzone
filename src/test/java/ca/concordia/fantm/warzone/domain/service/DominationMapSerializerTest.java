package ca.concordia.fantm.warzone.domain.service;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;

import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import java.util.LinkedHashSet;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DominationMapSerializerTest {

  private MapSerializer d_mapSerializer;

  @BeforeEach
  void setUp() {
    d_mapSerializer = new DominationMapSerializer();
  }

  @Test
  void testDeserialize_successful() throws MapSerializationException {
    String l_mapContent =
        """
            ;comments
            ;comments
            test
            name test
            ver 2

            [continents]
            North-America 6 yellow
            Europe 6 blue

            [countries]
            1 Alaska 1 3 4
            2 Northwest-Territory 1 3 4
            3 Scandinavia 2 3 4
            4 Russia 2 3 4

            [borders]
            1 2 3
            2 1 3
            3 1 4
            4 3 1
            """;

    GameMap l_gameMap = d_mapSerializer.deserialize(l_mapContent);
    assertThat(l_gameMap.getContinents().size(), is(2));
    assertThat(l_gameMap.getCountry("Scandinavia").getNeighbors().size(), is(3));
  }

  @Test
  void testDeserialize_invalidMetadata() {
    String l_mapContent =
        """
            test
            ver 2
            @@3dewq#!

            [continents]
            North-America 6 yellow

            [countries]
            1 Alaska 1 3 4
            2 Northwest-Territory 1 3 4

            [borders]
            1 2
            """;

    MapSerializationException l_thrownException =
        assertThrows(
            MapSerializationException.class, () -> d_mapSerializer.deserialize(l_mapContent));
    assertThat(l_thrownException.getMessage(), is("Unexpected characters '@@3dewq#!' at line 3."));
  }

  @Test
  void testDeserialize_WrongSectionOrder() throws MapSerializationException {
    String l_mapContent =
        """
            test
            name world
            circle 25

            [countries]
            1 Alaska 1 3 4
            2 Northwest-Territory 1 3 4

            [continents]
            North-America 6 yellow

            [borders]
            1 2
            """;

    MapSerializationException thrownException =
        assertThrows(
            MapSerializationException.class, () -> d_mapSerializer.deserialize(l_mapContent));
    assertThat(thrownException.getMessage(), is("Continent with ID 1 does not exist at line 6."));
  }

  @Test
  void testDeserialize_InvalidCountryID() throws MapSerializationException {
    String mapContent =
        """
            test

            [continents]
            North-America 6 yellow

            [countries]
            @@3d5 Alaska 1 3 4
            2 Northwest-Territory 1 3 4

            [borders]
            1 2
            """;

    MapSerializationException l_thrownException =
        assertThrows(
            MapSerializationException.class, () -> d_mapSerializer.deserialize(mapContent));
    assertThat(l_thrownException.getMessage(), is("Unexpected characters at line 7."));
  }

  @Test
  void testDeserialize_UnexpectedCharacters() throws MapSerializationException {
    String l_mapContent =
        """
            test

            [continents]
            North-America 6 yellow

            [countries]
            1 Alaska 1 3 4
            2 Northwest-Territory 1 3 4

            random @#de characters

            [borders]
            1 2
            """;

    MapSerializationException l_thrownException =
        assertThrows(
            MapSerializationException.class, () -> d_mapSerializer.deserialize(l_mapContent));
    assertThat(
        l_thrownException.getMessage(), is("Unexpected characters 'random @#d...' at line 10."));
  }

  @Test
  void testSerialize_successful() {
    GameMap gameMap = createGameMap();
    String l_expectedMapContent =
        """
            [continents]
            North America 5
            Europe 3

            [countries]
            1 Canada 1
            2 USA 1
            3 France 2
            4 Germany 2

            [borders]
            1 2
            2 1
            3 4
            4 3""";

    String l_actualMapContent = d_mapSerializer.serialize(gameMap);
    assertThat(l_expectedMapContent, is(l_actualMapContent));
  }

  private GameMap createGameMap() {
    GameMap map = new GameMap();

    Continent l_northAmerica = new Continent("North America", 5);
    Continent l_europe = new Continent("Europe", 3);

    Country l_canada = new Country("Canada");
    Country l_usa = new Country("USA");
    Country l_france = new Country("France");
    Country l_germany = new Country("Germany");

    l_canada.addNeighbor(l_usa);
    l_usa.addNeighbor(l_canada);
    l_france.addNeighbor(l_germany);
    l_germany.addNeighbor(l_france);

    l_northAmerica.addCountry(l_canada);
    l_northAmerica.addCountry(l_usa);
    l_europe.addCountry(l_france);
    l_europe.addCountry(l_germany);

    Set<Continent> l_continents = new LinkedHashSet<>();
    l_continents.add(l_northAmerica);
    l_continents.add(l_europe);

    map.addContinent(l_northAmerica);
    map.addContinent(l_europe);

    return map;
  }
}
