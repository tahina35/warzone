package ca.concordia.fantm.warzone.domain.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Unit tests for {@link ExecuteOrderService}'s {@code executeDeploy} method. */
@ExtendWith(MockitoExtension.class)
public class ExecuteOrderServiceTest {
  /** Default constructor for ExecuteOrderServiceTest. */
  public ExecuteOrderServiceTest() {}

  /** Mocked instance of {@link GameplayStorage}. */
  @Mock private GameplayStorage d_gameplayStorage;

  /** Mocked instance of {@link GameMap}. */
  @Mock private GameMap d_gameMap;

  private ExecuteOrderService d_executeOrderService;

  /** A stub Random implementation to return a constant double value. */
  static class StubRandom extends Random {
    private final double d_value;

    public StubRandom(double p_value) {
      this.d_value = p_value;
    }

    @Override
    public double nextDouble() {
      return d_value;
    }
  }

  /** Sets up test dependencies before each test case. */
  @BeforeEach
  public void setUp() {
    // Use a StubRandom that returns 0.5 to avoid triggering random failure.
    d_executeOrderService = new ExecuteOrderService(d_gameplayStorage, new StubRandom(0.5));
    when(d_gameplayStorage.getGameMap()).thenReturn(d_gameMap);
  }

  /**
   * Tests a successful deployment where the country exists, is owned by the player, and the player
   * has sufficient reinforcements.
   *
   * @throws OrderException if the country doesn't exist, the player doesn't own it, or if
   *     reinforcements are insufficient
   */
  @Test
  public void testExecuteDeploySuccess() throws OrderException {
    String l_countryName = "CountryA";
    int l_numReinforcements = 5;

    // Create mocks for the player and country.
    Player l_player = mock(Player.class);
    Country l_country = mock(Country.class);

    // Set up expectations.
    when(l_player.getReinforcements()).thenReturn(10);
    when(d_gameMap.getCountry(l_countryName)).thenReturn(l_country);
    when(l_country.getOwner()).thenReturn(l_player);

    // Execute the deploy order.
    d_executeOrderService.executeDeploy(l_player, l_countryName, l_numReinforcements);

    // Verify that the country's armies were incremented and the player's reinforcements reduced.
    verify(l_country).addArmies(eq(l_numReinforcements));
    verify(l_player).removeReinforcements(eq(l_numReinforcements));
  }

  /** Tests that an OrderException is thrown when the specified country is not found. */
  @Test
  public void testExecuteDeployCountryNotFound() {
    String l_countryName = "NonExistentCountry";
    int l_numReinforcements = 3;

    Player l_player = mock(Player.class);
    when(l_player.getName()).thenReturn("Player1");

    // Configure the gameplay storage to return null for the given country.
    when(d_gameMap.getCountry(l_countryName)).thenReturn(null);

    assertThrows(
        OrderException.class,
        () -> d_executeOrderService.executeDeploy(l_player, l_countryName, l_numReinforcements));
  }

  /** Tests that an OrderException is thrown when the player does not own the target country. */
  @Test
  public void testExecuteDeployCountryNotOwned() {
    String l_countryName = "CountryB";
    int l_numReinforcements = 4;

    Player l_player = mock(Player.class);
    Player l_otherPlayer = mock(Player.class);
    when(l_player.getName()).thenReturn("Player1");

    Country l_country = mock(Country.class);

    when(d_gameMap.getCountry(l_countryName)).thenReturn(l_country);
    when(l_country.getOwner()).thenReturn(l_otherPlayer);

    assertThrows(
        OrderException.class,
        () -> d_executeOrderService.executeDeploy(l_player, l_countryName, l_numReinforcements));
  }

  /**
   * Tests that an OrderException is thrown when the player requests more reinforcements than
   * available.
   */
  @Test
  public void testExecuteDeployInsufficientReinforcements() {
    String p_countryName = "CountryC";
    int p_numReinforcements = 8;

    Player p_player = mock(Player.class);
    Country l_country = mock(Country.class);

    when(p_player.getName()).thenReturn("Player1");
    // Set the available reinforcements lower than requested.
    when(p_player.getReinforcements()).thenReturn(5);
    when(d_gameMap.getCountry(p_countryName)).thenReturn(l_country);
    when(l_country.getOwner()).thenReturn(p_player);

    assertThrows(
        OrderException.class,
        () -> d_executeOrderService.executeDeploy(p_player, p_countryName, p_numReinforcements));
  }

  /**
   * Tests that a random failure event is triggered (i.e. OrderException is thrown) when the random
   * value is below 0.2.
   */
  @Test
  public void testExecuteDeployRandomFailure() {
    String l_countryName = "CountryD";
    int l_numReinforcements = 2;

    Player l_player = mock(Player.class);
    Country l_country = mock(Country.class);

    when(l_player.getName()).thenReturn("Player1");
    when(l_player.getReinforcements()).thenReturn(10);
    when(d_gameMap.getCountry(l_countryName)).thenReturn(l_country);
    when(l_country.getOwner()).thenReturn(l_player);

    // Use a StubRandom that always returns 0.1 to trigger the random failure event.
    ExecuteOrderService d_executeOrderServiceRandom =
        new ExecuteOrderService(d_gameplayStorage, new StubRandom(0.1));

    assertThrows(
        OrderException.class,
        () ->
            d_executeOrderServiceRandom.executeDeploy(
                l_player, l_countryName, l_numReinforcements));
  }
}
