package ca.concordia.fantm.warzone.domain.service;

import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.exceptions.GameplayException;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for the {@link GameplayService} class. Ensures proper functionality of player
 * management and country assignment.
 */
@ExtendWith(MockitoExtension.class)
public class GameplayServiceTest {

  /** Default constructor for GameplayServiceTest. */
  public GameplayServiceTest() {}

  /** Mocked instance of {@link GameplayStorage}. */
  @Mock private GameplayStorage d_gameplayStorage;

  /** Mocked instance of {@link GameplayService}. */
  @InjectMocks private GameplayService d_gameplayService;

  /** Sets up the test environment before each test case. */
  @BeforeEach
  void setUp() {
    d_gameplayService = new GameplayService(d_gameplayStorage);
  }

  /**
   * Tests that a player is added successfully when they do not already exist.
   *
   * @throws GameplayException in case test fails
   */
  @Test
  void addPlayer_ShouldAddPlayer_WhenPlayerDoesNotExist() throws GameplayException {
    String l_playerName = "Alice";
    Mockito.when(d_gameplayStorage.containsPlayer(l_playerName)).thenReturn(false);

    var l_continent = new Continent("test", 1);
    l_continent.addCountry(new Country("1"));

    GameMap l_gameMap = Mockito.mock(GameMap.class);
    Mockito.when(l_gameMap.getContinents()).thenReturn(Set.of(l_continent));
    Mockito.when(d_gameplayStorage.getGameMap()).thenReturn(l_gameMap);

    d_gameplayService.addPlayer(l_playerName);

    Mockito.verify(d_gameplayStorage).addPlayer(Mockito.any(Player.class));
  }

  /** Tests that an exception is thrown when attempting to add an already existing player. */
  @Test
  void addPlayer_ShouldThrowException_WhenPlayerAlreadyExists() {
    String l_playerName = "Alice";
    Mockito.when(d_gameplayStorage.containsPlayer(l_playerName)).thenReturn(true);

    Assertions.assertThrows(
        GameplayException.class, () -> d_gameplayService.addPlayer(l_playerName));
  }

  /**
   * Tests that a player is removed successfully when they exist.
   *
   * @throws GameplayException in case test fails
   */
  @Test
  void removePlayer_ShouldRemovePlayer_WhenPlayerExists() throws GameplayException {
    String l_playerName = "Alice";
    Mockito.when(d_gameplayStorage.containsPlayer(l_playerName)).thenReturn(true);

    d_gameplayService.removePlayer(l_playerName);

    Mockito.verify(d_gameplayStorage).removePlayer(l_playerName);
  }

  /** Tests that an exception is thrown when attempting to remove a non-existing player. */
  @Test
  void removePlayer_ShouldThrowException_WhenPlayerDoesNotExist() {
    String l_playerName = "Alice";
    Mockito.when(d_gameplayStorage.containsPlayer(l_playerName)).thenReturn(false);

    Assertions.assertThrows(
        GameplayException.class, () -> d_gameplayService.removePlayer(l_playerName));
  }

  /** Tests that all players are retrieved correctly. */
  @Test
  void getPlayers_ShouldReturnAllPlayers() {
    List<Player> l_players = List.of(new Player("Alice"), new Player("Bob"));
    Mockito.when(d_gameplayStorage.getPlayers()).thenReturn(l_players);

    Collection<Player> l_result = d_gameplayService.getPlayers();

    Assertions.assertEquals(l_players, l_result);
  }

  /**
   * Tests that countries are assigned evenly among players.
   *
   * @throws GameplayException in case test fails
   */
  @Test
  void assignCountries_ShouldDistributeCountriesEvenly() throws GameplayException {
    Player l_player1 = new Player("Alice");
    Player l_player2 = new Player("Bob");
    List<Player> l_players = List.of(l_player1, l_player2);
    Mockito.when(d_gameplayStorage.getPlayers()).thenReturn(l_players);

    Continent l_america = new Continent("America", 1);
    l_america.addCountry(new Country("Canada"));
    l_america.addCountry(new Country("USA"));
    l_america.addCountry(new Country("Mexico"));

    Continent l_europe = new Continent("Europe", 1);
    l_europe.addCountry(new Country("Germany"));
    l_europe.addCountry(new Country("England"));
    l_europe.addCountry(new Country("Italy"));

    var l_map = new GameMap();
    l_map.addContinent(l_america);
    l_map.addContinent(l_europe);

    Mockito.when(d_gameplayStorage.getGameMap()).thenReturn(l_map);

    Collection<Player> l_result = d_gameplayService.assignCountries();

    Assertions.assertEquals(2, l_result.size());
    Assertions.assertTrue(
        l_player1.getCountries().size() == 3 && l_player2.getCountries().size() == 3);
  }

  /**
   * Tests that an exception is thrown when trying to assign countries with less than two players.
   */
  @Test
  void assignCountries_ShouldThrowException_WhenLessThanTwoPlayers() {
    Mockito.when(d_gameplayStorage.getPlayers()).thenReturn(List.of(new Player("Alice")));

    Assertions.assertThrows(GameplayException.class, () -> d_gameplayService.assignCountries());
  }

  /** Tests that cheat method captures adjacent enemy countries and doubles their armies. */
  @Test
  void cheat_ShouldCaptureAdjacentEnemyCountries() {
    Player l_player = new Player("Alice");
    Country l_ownedCountry = new Country("1");
    Country l_enemyCountry = new Country("2");
    int initialEnemyArmies = 5;
    l_enemyCountry.setArmies(initialEnemyArmies); // Set initial armies
    l_ownedCountry.addNeighbor(l_enemyCountry);
    l_enemyCountry.addNeighbor(l_ownedCountry);
    l_player.addCountry(l_ownedCountry);

    Continent l_continent = new Continent("TestContinent", 5);
    l_continent.addCountry(l_ownedCountry);
    l_continent.addCountry(l_enemyCountry);

    GameMap l_gameMap = Mockito.mock(GameMap.class);
    Mockito.when(l_gameMap.getContinents()).thenReturn(Set.of(l_continent));
    Mockito.when(d_gameplayStorage.getGameMap()).thenReturn(l_gameMap);

    Collection<Country> l_capturedCountries = d_gameplayService.cheat(l_player);

    Assertions.assertEquals(1, l_capturedCountries.size());
    Assertions.assertTrue(l_capturedCountries.contains(l_enemyCountry));
    Assertions.assertEquals(l_player, l_enemyCountry.getOwner());
    Assertions.assertEquals(initialEnemyArmies * 2, l_enemyCountry.getNumArmies());
  }
}
