package ca.concordia.fantm.warzone.domain.playerbehavior;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import ca.concordia.fantm.warzone.domain.service.IssueOrderService;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Unit tests for {@link AggressivePlayerBehavior}. */
@ExtendWith(MockitoExtension.class)
class AggressivePlayerBehaviorTest {

  /** Base instance of {@link AggressivePlayerBehavior}. */
  private AggressivePlayerBehavior d_aggressivePlayerBehavior;

  /** Mocked instance of {@link IssueOrderService}. */
  @Mock private IssueOrderService d_issueOrderServiceMock;

  /** Mocked instance of {@link GameplayStorage}. */
  @Mock private GameplayStorage d_gameplayStorageMock;

  /** Mocked instance of {@link Player}. */
  @Mock private Player d_playerMock;

  /** Mocked instance of {@link Player}. */
  @Mock private Player d_enemyPlayerMock;

  /** the strongest country of the player */
  private Country d_strongestCountry;

  @BeforeEach
  void setUp() {

    d_aggressivePlayerBehavior =
        new AggressivePlayerBehavior(d_issueOrderServiceMock, d_gameplayStorageMock, null);

    // Create countries
    d_strongestCountry = new Country("StrongestCountry");
    d_strongestCountry.setArmies(10);
    d_strongestCountry.setOwner(d_playerMock);

    Country l_france = new Country("France");
    l_france.setArmies(3);
    l_france.setOwner(d_playerMock);

    Country l_spain = new Country("Spain");
    l_spain.setArmies(2);
    l_spain.setOwner(d_playerMock);

    Country l_italy = new Country("Italy");
    l_italy.setArmies(1);
    l_italy.setOwner(d_enemyPlayerMock);

    // Setup country connections
    d_strongestCountry.addNeighbor(l_france);
    l_france.addNeighbor(d_strongestCountry);

    l_france.addNeighbor(l_spain);
    l_spain.addNeighbor(l_france);

    l_spain.addNeighbor(l_italy);
    l_italy.addNeighbor(l_spain);

    // Setup player
    Set<Country> l_playerCountries = new HashSet<>();
    l_playerCountries.add(d_strongestCountry);
    l_playerCountries.add(l_france);
    l_playerCountries.add(l_spain);

    when(d_playerMock.getCountries()).thenReturn(l_playerCountries);

    // Set up common mock behaviors
    when(d_playerMock.getName()).thenReturn("AggressivePlayer");

    // when(d_playerMock.getCountries()).thenReturn(playerCountries);
  }

  /** Verify that a deploy order is issued. */
  @Test
  void test_issueDeployOrder() throws OrderException {
    when(d_playerMock.getAvailableReinforcements()).thenReturn(5);
    when(d_playerMock.getName()).thenReturn("AggressivePlayer");

    List<String> l_result = d_aggressivePlayerBehavior.issueOrder(d_playerMock);

    // Assert
    verify(d_issueOrderServiceMock).issueDeploy(d_playerMock, "StrongestCountry", 5);
    assertEquals(1, l_result.size());
  }

  /** Verify that an advance order to attack an enemy country is issued. */
  @Test
  void test_attackEnemyCountry() throws OrderException {

    when(d_playerMock.getAvailableReinforcements()).thenReturn(0);

    // Setup direct enemy neighbor for strongest country
    Country l_adjacentEnemyNeighbor = new Country("AdjacentEnemyNeighbor");
    l_adjacentEnemyNeighbor.setArmies(1);
    l_adjacentEnemyNeighbor.setOwner(d_enemyPlayerMock);

    d_strongestCountry.addNeighbor(l_adjacentEnemyNeighbor);
    l_adjacentEnemyNeighbor.addNeighbor(d_strongestCountry);

    List<String> result = d_aggressivePlayerBehavior.issueOrder(d_playerMock);

    // Assert
    verify(d_issueOrderServiceMock)
        .issueAdvance(
            eq(d_playerMock), eq("StrongestCountry"), eq("AdjacentEnemyNeighbor"), eq(10));
    assertEquals(1, result.size());
  }

  /**
   * Verify that an advance order from the strongest country to a neighbor close to an enemy country
   * was issued.
   */
  @Test
  void test_advanceArmiesToClosestEnemyCountry() throws OrderException {

    when(d_playerMock.getAvailableReinforcements()).thenReturn(0);

    List<String> result = d_aggressivePlayerBehavior.issueOrder(d_playerMock);

    // Assert
    verify(d_issueOrderServiceMock)
        .issueAdvance(eq(d_playerMock), eq("StrongestCountry"), eq("France"), eq(10));
    assertEquals(1, result.size());
  }

  /** Verify that armies are moved towards the strongest country. */
  @Test
  void test_MoveArmies() throws OrderException {
    //  Call with reinforcements to initialize d_countryMovementIterator
    when(d_playerMock.getAvailableReinforcements()).thenReturn(5);
    d_aggressivePlayerBehavior.issueOrder(d_playerMock);

    when(d_playerMock.getAvailableReinforcements()).thenReturn(0);

    // Call with no reinforcements to set d_hasAttacked = true
    d_aggressivePlayerBehavior.issueOrder(d_playerMock);

    // Set up a direct enemy neighbor
    Country l_adjacentEnemyNeighbor = new Country("Slovenia");
    l_adjacentEnemyNeighbor.setArmies(1);
    l_adjacentEnemyNeighbor.setOwner(d_enemyPlayerMock);

    d_strongestCountry.addNeighbor(l_adjacentEnemyNeighbor);
    l_adjacentEnemyNeighbor.addNeighbor(d_strongestCountry);

    List<String> result = d_aggressivePlayerBehavior.issueOrder(d_playerMock);

    // Assert - should try to advance from PlayerCountry1 to StrongCountry
    verify(d_issueOrderServiceMock)
        .issueAdvance(eq(d_playerMock), eq("France"), eq("StrongestCountry"), eq(3));

    assertEquals(1, result.size());
  }
}
