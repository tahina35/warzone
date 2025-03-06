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

  private ValidateMapService validateMapService;
  private GameMap gameMap;

  /** Initializes the test setup before each test case. */
  @BeforeEach
  void setUp() {
    validateMapService = new ValidateMapService();
    gameMap = new GameMap();
  }

  /** Tests that a valid map with properly connected countries does not throw an exception. */
  @Test
  void testValidMap() {
    Country country1 = new Country("C1");
    Country country2 = new Country("C2");
    Country country3 = new Country("C3");
    Country country4 = new Country("C4");
    Country country5 = new Country("C5");

    country1.addNeighbor(country2);
    country2.addNeighbor(country1);
    country2.addNeighbor(country3);
    country3.addNeighbor(country2);
    country3.addNeighbor(country4);
    country4.addNeighbor(country3);
    country4.addNeighbor(country5);
    country5.addNeighbor(country4);

    Continent continent = new Continent("Continent1", 5);
    continent.addCountry(country1);
    continent.addCountry(country2);
    continent.addCountry(country3);
    continent.addCountry(country4);
    continent.addCountry(country5);

    gameMap.addContinent(continent);

    assertDoesNotThrow(
        () -> validateMapService.validate(gameMap), "Valid map should not throw an exception.");
  }

  /** Tests that a map with disconnected countries within the same continent throws an exception. */
  @Test
  void testDisconnectedMap() {
    Country country1 = new Country("C1");
    Country country2 = new Country("C2");

    Continent continent = new Continent("Continent1", 5);
    continent.addCountry(country1);
    continent.addCountry(country2);
    gameMap.addContinent(continent);

    assertThrows(InvalidMapException.class, () -> validateMapService.validate(gameMap));
  }

  /** Tests that a map with fewer than two countries in a continent throws an exception. */
  @Test
  void testMapWithTooFewCountries() {
    Country country1 = new Country("C1");

    Continent continent = new Continent("Continent1", 5);
    continent.addCountry(country1);
    gameMap.addContinent(continent);

    assertThrows(InvalidMapException.class, () -> validateMapService.validate(gameMap));
  }

  /** Tests that a map with an empty continent (no countries) throws an exception. */
  @Test
  void testMapWithEmptyContinent() {
    Continent emptyContinent = new Continent("EmptyContinent", 5);
    gameMap.addContinent(emptyContinent);

    assertThrows(InvalidMapException.class, () -> validateMapService.validate(gameMap));
  }

  /** Tests that a completely empty map with no continents throws an exception. */
  @Test
  void testCompletelyEmptyMap() {
    assertThrows(InvalidMapException.class, () -> validateMapService.validate(gameMap));
  }

  /**
   * Tests that a continent where at least one country is disconnected from the rest (but still
   * connected to countries in other continents) throws an exception.
   */
  @Test
  void testContinentNotInternallyConnected() {
    Country country1 = new Country("C1");
    Country country2 = new Country("C2");
    Country country3 = new Country("C3");
    Country country4 = new Country("C4");

    country1.addNeighbor(country2);
    country2.addNeighbor(country1);
    country2.addNeighbor(country3);
    country3.addNeighbor(country2);

    Continent continent1 = new Continent("Continent1", 5);
    continent1.addCountry(country1);
    continent1.addCountry(country2);
    continent1.addCountry(country3);
    continent1.addCountry(country4); // country4 is in the same continent but disconnected

    Continent continent2 = new Continent("Continent2", 5);
    Country country5 = new Country("C5");
    country5.addNeighbor(country1);
    country5.addNeighbor(country4);
    continent2.addCountry(country5);

    gameMap.addContinent(continent1);
    gameMap.addContinent(continent2);

    assertThrows(InvalidMapException.class, () -> validateMapService.validate(gameMap));
  }
}
