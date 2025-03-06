package ca.concordia.fantm.warzone.domain.service;

import static org.junit.jupiter.api.Assertions.*;

import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.exceptions.InvalidMapException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ValidateMapServiceTest {

  private ValidateMapService validateMapService;
  private GameMap gameMap;

  @BeforeEach
  void setUp() {
    validateMapService = new ValidateMapService();
    gameMap = new GameMap();
  }

  @Test
  void testValidMap() {
    // Create countries
    Country country1 = new Country("C1");
    Country country2 = new Country("C2");
    Country country3 = new Country("C3");
    Country country4 = new Country("C4");
    Country country5 = new Country("C5");

    // Connect countries
    country1.addNeighbor(country2);
    country2.addNeighbor(country1);
    country2.addNeighbor(country3);
    country3.addNeighbor(country2);
    country3.addNeighbor(country4);
    country4.addNeighbor(country3);
    country4.addNeighbor(country5);
    country5.addNeighbor(country4);

    // Assign to continent
    Continent continent = new Continent("Continent1", 5);
    continent.addCountry(country1);
    continent.addCountry(country2);
    continent.addCountry(country3);
    continent.addCountry(country4);
    continent.addCountry(country5);

    gameMap.addContinent(continent);

    // Validate (should NOT throw an exception)
    assertDoesNotThrow(
        () -> validateMapService.validate(gameMap), "Valid map should not throw an exception.");
  }

  @Test
  void testDisconnectedMap() {
    // Create two disconnected countries
    Country country1 = new Country("C1");
    Country country2 = new Country("C2");

    Continent continent = new Continent("Continent1", 5);
    continent.addCountry(country1);
    continent.addCountry(country2);
    gameMap.addContinent(continent);

    // Expect an InvalidMapException
    assertThrows(InvalidMapException.class, () -> validateMapService.validate(gameMap));
  }

  @Test
  void testMapWithTooFewCountries() {
    // Create only 1 country (less than 2)
    Country country1 = new Country("C1");

    // Assign to continent
    Continent continent = new Continent("Continent1", 5);
    continent.addCountry(country1);
    gameMap.addContinent(continent);

    // Expect an InvalidMapException
    assertThrows(InvalidMapException.class, () -> validateMapService.validate(gameMap));
  }

  @Test
  void testMapWithEmptyContinent() {
    // Create a continent with no countries
    Continent emptyContinent = new Continent("EmptyContinent", 5);
    gameMap.addContinent(emptyContinent);

    // Expect an InvalidMapException
    assertThrows(InvalidMapException.class, () -> validateMapService.validate(gameMap));
  }

  @Test
  void testCompletelyEmptyMap() {
    // No continents, no countries

    // Expect an InvalidMapException
    assertThrows(InvalidMapException.class, () -> validateMapService.validate(gameMap));
  }
}
