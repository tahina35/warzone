package ca.concordia.fantm.warzone.domain.service;

import static org.junit.jupiter.api.Assertions.*;

import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.exceptions.InvalidMapException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the {@link ValidateMapService} class. Ensures that map validation rules are
 * correctly enforced.
 */
class ValidateMapServiceTest {

  private ValidateMapService d_validateMapService;
  private GameMap d_gameMap;

  /** Initializes the test setup before each test case. */
  @BeforeEach
  void setUp() {
    d_validateMapService = new ValidateMapService();
    d_gameMap = new GameMap();
  }

  /** Tests that a valid map with properly connected countries does not throw an exception. */
  @Test
  void testValidMap() {
    Country l_country1 = new Country("C1");
    Country l_country2 = new Country("C2");
    Country l_country3 = new Country("C3");
    Country l_country4 = new Country("C4");
    Country l_country5 = new Country("C5");

    l_country1.addNeighbor(l_country2);
    l_country2.addNeighbor(l_country1);
    l_country2.addNeighbor(l_country3);
    l_country3.addNeighbor(l_country2);
    l_country3.addNeighbor(l_country4);
    l_country4.addNeighbor(l_country3);
    l_country4.addNeighbor(l_country5);
    l_country5.addNeighbor(l_country4);

    Continent l_continent = new Continent("Continent1", 5);
    l_continent.addCountry(l_country1);
    l_continent.addCountry(l_country2);
    l_continent.addCountry(l_country3);
    l_continent.addCountry(l_country4);
    l_continent.addCountry(l_country5);

    d_gameMap.addContinent(l_continent);

    assertDoesNotThrow(
        () -> d_validateMapService.validate(d_gameMap), "Valid map should not throw an exception.");
  }

  /** Tests that a map with disconnected countries within the same continent throws an exception. */
  @Test
  void testDisconnectedMap() {
    Country l_country1 = new Country("C1");
    Country l_country2 = new Country("C2");

    Continent l_continent = new Continent("Continent1", 5);
    l_continent.addCountry(l_country1);
    l_continent.addCountry(l_country2);
    d_gameMap.addContinent(l_continent);

    assertThrows(InvalidMapException.class, () -> d_validateMapService.validate(d_gameMap));
  }

  /** Tests that a map with fewer than two countries in a continent throws an exception. */
  @Test
  void testMapWithTooFewCountries() {
    Country l_country1 = new Country("C1");

    Continent l_continent = new Continent("Continent1", 5);
    l_continent.addCountry(l_country1);
    d_gameMap.addContinent(l_continent);

    assertThrows(InvalidMapException.class, () -> d_validateMapService.validate(d_gameMap));
  }

  /** Tests that a map with an empty continent (no countries) throws an exception. */
  @Test
  void testMapWithEmptyContinent() {
    Continent l_emptyContinent = new Continent("EmptyContinent", 5);
    d_gameMap.addContinent(l_emptyContinent);

    assertThrows(InvalidMapException.class, () -> d_validateMapService.validate(d_gameMap));
  }

  /** Tests that a completely empty map with no continents throws an exception. */
  @Test
  void testCompletelyEmptyMap() {
    assertThrows(InvalidMapException.class, () -> d_validateMapService.validate(d_gameMap));
  }

  /**
   * Tests that a continent where at least one country is disconnected from the rest (but still
   * connected to countries in other continents) throws an exception.
   */
  @Test
  void testContinentNotInternallyConnected() {
    Country l_country1 = new Country("C1");
    Country l_country2 = new Country("C2");
    Country l_country3 = new Country("C3");
    Country l_country4 = new Country("C4");

    l_country1.addNeighbor(l_country2);
    l_country2.addNeighbor(l_country1);
    l_country2.addNeighbor(l_country3);
    l_country3.addNeighbor(l_country2);

    Continent l_continent1 = new Continent("Continent1", 5);
    l_continent1.addCountry(l_country1);
    l_continent1.addCountry(l_country2);
    l_continent1.addCountry(l_country3);
    l_continent1.addCountry(l_country4); // country4 is in the same continent but disconnected

    Continent l_continent2 = new Continent("Continent2", 5);
    Country l_country5 = new Country("C5");
    l_country5.addNeighbor(l_country1);
    l_country5.addNeighbor(l_country4);
    l_continent2.addCountry(l_country5);

    d_gameMap.addContinent(l_continent1);
    d_gameMap.addContinent(l_continent2);

    assertThrows(InvalidMapException.class, () -> d_validateMapService.validate(d_gameMap));
  }
}
