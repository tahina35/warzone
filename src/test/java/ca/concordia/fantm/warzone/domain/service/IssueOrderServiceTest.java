package ca.concordia.fantm.warzone.domain.service;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import ca.concordia.fantm.warzone.domain.order.DeployOrder;
import ca.concordia.fantm.warzone.domain.order.Order;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/**
 * Unit tests for the {@link IssueOrderService}.
 *
 * <p>This test suite verifies that deploy orders are correctly issued and that appropriate
 * exceptions are thrown when:
 *
 * <ul>
 *   <li>the country does not exist
 *   <li>the country is not owned by the player
 *   <li>the player has insufficient reinforcements
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.STRICT_STUBS)
public class IssueOrderServiceTest {

  /** Default constructor for IssueOrderServiceTest. */
  public IssueOrderServiceTest() {}

  /** Mocked instance of {@link GameplayStorage}. */
  @Mock private GameplayStorage d_gameplayStorage;

  /** Mocked instance of {@link GameMap}. */
  @Mock private GameMap d_gameMap;

  /** Mocked instance of {@link Country}. */
  @Mock private Country d_country;

  /** The instance of {@link IssueOrderService}. */
  private IssueOrderService d_issueOrderService;

  /**
   * Sets up the test fixture before each test method.
   *
   * <p>This method initializes the game map mock and the order service instance, ensuring that the
   * gameplay storage returns the correct game map.
   */
  @BeforeEach
  public void setUp() {
    when(d_gameplayStorage.getGameMap()).thenReturn(d_gameMap);
    d_issueOrderService = new IssueOrderService(d_gameplayStorage);
  }

  /**
   * Tests that a deploy order is successfully issued when the country exists, is owned by the
   * player, and sufficient reinforcements are available.
   *
   * @throws OrderException if an error occurs during order issuance (not expected in this test)
   */
  @Test
  public void testIssueDeploySuccess() throws OrderException {
    Player l_player = new Player("Player1");
    l_player.addReinforcements(10);
    when(d_gameMap.getCountry("CountryA")).thenReturn(d_country);
    when(d_country.getName()).thenReturn("CountryA");
    when(d_country.getOwner()).thenReturn(l_player);

    d_issueOrderService.issueDeploy(l_player, "CountryA", 5);

    List<Order> l_playerOrders = l_player.getOrders();
    assertThat(l_playerOrders, hasSize(1));
    DeployOrder l_deployOrder = (DeployOrder) l_playerOrders.getFirst();
    assertThat(l_deployOrder.getNumReinforcements(), is(5));
    assertThat(l_deployOrder.getSummary(), containsString("CountryA"));
  }

  /** Tests that issuing a deploy order for a non-existent country throws an OrderException. */
  @Test
  public void testIssueDeployNonExistentCountry() {
    Player l_player = new Player("Player1");
    l_player.addReinforcements(10);
    when(d_gameMap.getCountry("NonExistentCountry")).thenReturn(null);

    assertThrows(
        OrderException.class,
        () -> d_issueOrderService.issueDeploy(l_player, "NonExistentCountry", 5));
  }

  /**
   * Tests that issuing a deploy order for a country not owned by the player throws an
   * OrderException.
   */
  @Test
  public void testIssueDeployCountryNotOwned() {
    Player l_player = new Player("Player1");
    l_player.addReinforcements(10);
    Player l_owner = new Player("Owner");
    when(d_gameMap.getCountry("CountryA")).thenReturn(d_country);
    when(d_country.getOwner()).thenReturn(l_owner);

    assertThrows(
        OrderException.class, () -> d_issueOrderService.issueDeploy(l_player, "CountryA", 5));
  }

  /**
   * Tests that issuing a deploy order when the player has insufficient reinforcements throws an
   * OrderException.
   */
  @Test
  public void testIssueDeployInsufficientReinforcements() {
    Player l_player = new Player("Player1");

    // Set reinforcements to a value lower than required.
    l_player.addReinforcements(3);
    when(d_gameMap.getCountry("CountryA")).thenReturn(d_country);
    when(d_country.getOwner()).thenReturn(l_player);

    assertThrows(
        OrderException.class, () -> d_issueOrderService.issueDeploy(l_player, "CountryA", 5));
  }
}
