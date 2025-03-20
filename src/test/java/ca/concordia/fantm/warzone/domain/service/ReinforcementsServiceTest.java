package ca.concordia.fantm.warzone.domain.service;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the ReinforcementsService class. Tests focus on verifying the functionality of
 * reinforcement assignment, not the exact output messages.
 */
public class ReinforcementsServiceTest {

  /** Default constructor for ReinforcementsServiceTest. */
  public ReinforcementsServiceTest() {}

  /** The instance of {@link GameplayStorage} for managing player storage in a gameplay session. */
  private GameplayStorage d_gameplayStorage;

  /**
   * The instance of {@link ReinforcementsService} responsible for managing the assignment of
   * reinforcements to players based on the number of owned countries and continents.
   */
  private ReinforcementsService d_reinforcementsService;

  /** Sets up the test environment before each test case. */
  @BeforeEach
  void setUp() {
    d_gameplayStorage = mock(GameplayStorage.class);
    d_reinforcementsService = new ReinforcementsService(d_gameplayStorage);
  }

  /**
   * Test case where a player has countries but no continents. Verifies that the correct number of
   * reinforcements are assigned based on the number of countries.
   */
  @Test
  void assignReinforcements_ShouldAssignReinforcementsBasedOnCountries_WhenPlayerHasNoContinents() {
    Player l_player = new Player("Player1");

    Country l_country = mock(Country.class);
    when(l_country.getContinent()).thenReturn(mock(Continent.class)); // No continent
    l_player.addCountry(l_country);

    when(d_gameplayStorage.getPlayers()).thenReturn(Collections.singletonList(l_player));

    d_reinforcementsService.assignReinforcements();

    assertEquals(3, l_player.getReinforcements());
  }

  /**
   * Test case where a player has countries and fully owns a continent. Verifies that reinforcements
   * are assigned for both countries and continents.
   *
   * <p>The test ensures that the method assignReinforcements calculates and assigns the correct
   * amount of reinforcements based on the player's countries and the continents they own. It
   * assumes that a player who owns a continent should receive both country-based and
   * continent-based reinforcements.
   */
  @Test
  void
      assignReinforcements_ShouldAssignReinforcementsBasedOnCountriesAndContinents_WhenPlayerOwnsContinents() {

    Player l_player = new Player("Player1");

    Country l_country = new Country("Country1");

    Continent l_continent = new Continent("Continent1", 2);

    l_continent.addCountry(l_country);

    l_country.setContinent(l_continent);

    l_player.addCountry(l_country);

    // Mock the storage to return this l_player.
    when(d_gameplayStorage.getPlayers()).thenReturn(Collections.singletonList(l_player));

    // Run the method under test.
    d_reinforcementsService.assignReinforcements();

    // Assert the total reinforcements for the l_player (3 for countries + 2 for continent).
    // Here, we assume the method assigns 3 reinforcements based on countries and 2 based on the
    // continent.
    assertEquals(5, l_player.getReinforcements());
  }

  /**
   * Test case with multiple players: one with countries but no continents and one with both
   * countries and continents. Verifies that reinforcements are correctly assigned to multiple
   * players based on their territories.
   *
   * <p>The test ensures that players receive reinforcements both for their countries and
   * continents. Player 1 owns countries and a continent, while Player 2 only owns countries. The
   * test verifies that Player 1 receives reinforcements for both their countries and continent,
   * while Player 2 receives only country-based reinforcements.
   */
  @Test
  void
      assignReinforcements_ShouldAssignReinforcementsToMultiplePlayers_WhenPlayersHaveDifferentTerritories() {
    // Setup player 1 with countries and a continent.
    Player l_player1 = spy(new Player("Player1")); // Use spy to partially mock

    Set<Country> l_countries1 = new HashSet<>();
    Country l_country1 = mock(Country.class);
    Continent l_continent1 = mock(Continent.class);
    when(l_country1.getContinent()).thenReturn(l_continent1); // Assign continent to country
    l_countries1.add(l_country1);
    when(l_player1.getCountries()).thenReturn(l_countries1);

    // Setup continent reinforcements for l_player1.
    when(l_continent1.getReinforcementValue()).thenReturn(2);
    when(l_continent1.getCountries()).thenReturn(Collections.singleton(l_country1));

    // Setup player 2 with countries but no continents.
    Player l_player2 = spy(new Player("Player2"));
    Set<Country> l_countries2 = new HashSet<>();
    Country l_country2 = mock(Country.class);
    when(l_country2.getContinent()).thenReturn(mock(Continent.class)); // No continent
    l_countries2.add(l_country2);
    when(l_player2.getCountries()).thenReturn(l_countries2);

    // Mock the storage to return these players.
    when(d_gameplayStorage.getPlayers()).thenReturn(Arrays.asList(l_player1, l_player2));

    // Run the method under test.
    d_reinforcementsService.assignReinforcements();

    // Assert player 1 gets 5 reinforcements (3 from countries + 2 from continent).
    assertEquals(5, l_player1.getReinforcements());

    // Assert player 2 gets 3 reinforcements from their countries (no continents).
    assertEquals(3, l_player2.getReinforcements());
  }

  /**
   * Test case where a player owns 17 countries and does not fully own any continent. Verifies that
   * 5 reinforcements are awarded based solely on country count (using the formula max(3,
   * floor(17/3)) = 5).
   */
  @Test
  void assignReinforcements_ShouldAward5Reinforcements_ForPlayerWith17CountriesAndNoContinents() {
    Player l_player = new Player("Player1");

    Country l_missingCountry = mock(Country.class);
    Set<Country> l_allCountries = new HashSet<>();
    l_allCountries.add(l_missingCountry);
    Continent l_continent = mock(Continent.class);
    for (int i = 0; i < 17; i++) {
      Country l_country = mock(Country.class);
      when(l_country.getContinent()).thenReturn(l_continent);
      l_allCountries.add(l_country);
      l_player.addCountry(l_country);
    }
    when(l_continent.getCountries()).thenReturn(l_allCountries);

    when(d_gameplayStorage.getPlayers()).thenReturn(Collections.singletonList(l_player));

    d_reinforcementsService.assignReinforcements();

    assertThat(l_player.getReinforcements(), is(5));
  }
}
