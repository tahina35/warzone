package ca.concordia.fantm.warzone.domain.service;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;

import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.exceptions.MapSerializationException;
import ca.concordia.fantm.warzone.domain.service.mapSerializer.DominationMapSerializer;
import ca.concordia.fantm.warzone.domain.service.mapSerializer.MapSerializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DominationMapSerializerTest {

  private MapSerializer mapSerializer;

  @BeforeEach
  void setUp() {
    mapSerializer = new DominationMapSerializer();
  }

  @Test
  void testDeserialize_successful() throws MapSerializationException {
    String mapContent =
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

    GameMap gameMap = mapSerializer.deserialize(mapContent);
    assertThat(gameMap.getContinents().size(), is(2));
    assertThat(gameMap.getCountry("Scandinavia").getNeighbors().size(), is(3));
  }

  @Test
  void testDeserialize_invalidMetadata() {
    String mapContent =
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

    MapSerializationException thrownException =
        assertThrows(MapSerializationException.class, () -> mapSerializer.deserialize(mapContent));
    assertThat(thrownException.getMessage(), is("Unexpected characters '@@3dewq#!' at line 3."));
  }

  @Test
  void testDeserialize_WrongSectionOrder() throws MapSerializationException {
    String mapContent =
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
        assertThrows(MapSerializationException.class, () -> mapSerializer.deserialize(mapContent));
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

    MapSerializationException thrownException =
        assertThrows(MapSerializationException.class, () -> mapSerializer.deserialize(mapContent));
    assertThat(thrownException.getMessage(), is("Unexpected characters at line 7."));
  }

  @Test
  void testDeserialize_UnexpectedCharacters() throws MapSerializationException {
    String mapContent =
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

    MapSerializationException thrownException =
        assertThrows(MapSerializationException.class, () -> mapSerializer.deserialize(mapContent));
    assertThat(
        thrownException.getMessage(), is("Unexpected characters 'random @#d...' at line 10."));
  }
}
