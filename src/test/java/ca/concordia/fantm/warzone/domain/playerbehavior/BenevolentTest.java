package ca.concordia.fantm.warzone.domain.playerbehavior;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import ca.concordia.fantm.warzone.domain.service.GameplayService;
import ca.concordia.fantm.warzone.domain.service.IssueOrderService;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Unit tests for {@link Benevolent}. */
@ExtendWith(MockitoExtension.class)
public class BenevolentTest {

  private Benevolent d_benevolentBehavior;

  @Mock private IssueOrderService d_issueOrderServiceMock;
  @Mock private GameplayStorage d_gameplayStorageMock;
  @Mock private GameplayService d_gameplayServiceMock; // Needed for constructor
  @Mock private Player d_playerMock;
  @Mock private Player d_enemyPlayerMock; // For neighbor setup if needed

  private Country d_weakCountry;
  private Country d_strongCountry;
  private Country d_midCountryOwnedNeighbor;
  private Country d_weakOwnedNeighbor; // Weakest neighbor of strong country
  private Country d_enemyNeighbor;

  @BeforeEach
  void setUp() {
    // Instantiate the behavior with mocks
    d_benevolentBehavior =
        new Benevolent(d_issueOrderServiceMock, d_gameplayStorageMock, d_gameplayServiceMock);

    // Create countries
    d_weakCountry = new Country("Weakistan");
    d_weakCountry.setArmies(2);
    d_weakCountry.setOwner(d_playerMock);

    d_strongCountry = new Country("Fortressia");
    d_strongCountry.setArmies(10);
    d_strongCountry.setOwner(d_playerMock);

    d_midCountryOwnedNeighbor = new Country("Midland");
    d_midCountryOwnedNeighbor.setArmies(5);
    d_midCountryOwnedNeighbor.setOwner(d_playerMock);

    d_weakOwnedNeighbor = new Country("Borderland"); // Weakest neighbor of strong
    d_weakOwnedNeighbor.setArmies(3);
    d_weakOwnedNeighbor.setOwner(d_playerMock);

    d_enemyNeighbor = new Country("Enemy Territory");
    d_enemyNeighbor.setArmies(5);
    d_enemyNeighbor.setOwner(d_enemyPlayerMock);

    // Setup country connections (example)
    // Strong -> Mid, WeakNeighbor, Enemy
    d_strongCountry.addNeighbor(d_midCountryOwnedNeighbor);
    d_midCountryOwnedNeighbor.addNeighbor(d_strongCountry);

    d_strongCountry.addNeighbor(d_weakOwnedNeighbor);
    d_weakOwnedNeighbor.addNeighbor(d_strongCountry);

    d_strongCountry.addNeighbor(d_enemyNeighbor);
    d_enemyNeighbor.addNeighbor(d_strongCountry);

    // Weak -> Mid
    d_weakCountry.addNeighbor(d_midCountryOwnedNeighbor);
    d_midCountryOwnedNeighbor.addNeighbor(d_weakCountry);

    // Setup player mock
    Set<Country> l_playerCountries = new HashSet<>();
    l_playerCountries.add(d_weakCountry);
    l_playerCountries.add(d_strongCountry);
    l_playerCountries.add(d_midCountryOwnedNeighbor);
    l_playerCountries.add(d_weakOwnedNeighbor);

    when(d_playerMock.getCountries()).thenReturn(l_playerCountries);
  }

  /** Tests Deploy phase when reinforcements are available. */
  @Test
  void test_deployPhase_withReinforcements() throws OrderException {
    // Arrange
    int l_reinforcements = 5;
    when(d_playerMock.getName()).thenReturn("BenevolentPlayer");
    when(d_playerMock.getAvailableReinforcements()).thenReturn(l_reinforcements);

    List<String> l_result = d_benevolentBehavior.issueOrder(d_playerMock);

    // Should deploy all reinforcements to the weakest country (Weakistan)
    verify(d_issueOrderServiceMock).issueDeploy(d_playerMock, "Weakistan", l_reinforcements);
    assertEquals(1, l_result.size());
    assertTrue(l_result.getFirst().contains("deployed 5 reinforcements"));
    assertTrue(l_result.getFirst().contains("Weakistan"));
  }

  @Test
  void test_advancePhase_possibleMove() throws OrderException {
    // Arrange
    // Call once to get past deploy phase (counter becomes 1)
    when(d_playerMock.getName()).thenReturn("BenevolentPlayer");
    when(d_playerMock.getAvailableReinforcements()).thenReturn(0); // No reinforcements
    d_benevolentBehavior.issueOrder(d_playerMock);

    // Act: Second call, should be advance phase
    List<String> l_result = d_benevolentBehavior.issueOrder(d_playerMock);

    // Assert
    // Strongest is Fortressia (10). Weakest owned neighbor is Borderland (3). Move 9 armies.
    verify(d_issueOrderServiceMock).issueAdvance(d_playerMock, "Fortressia", "Borderland", 9);
    assertEquals(1, l_result.size());
    assertTrue(
        l_result.getFirst().contains("reinforced [Borderland] with 9 armies from [Fortressia]"));
  }

  @Test
  void test_fullTurnSequence() throws OrderException {
    // Create an InOrder verifier
    InOrder l_inOrder = inOrder(d_issueOrderServiceMock);

    // Arrange - Round 1, Deploy
    when(d_playerMock.getAvailableReinforcements()).thenReturn(5);
    when(d_playerMock.getName()).thenReturn("BenevolentPlayer");
    List<String> l_result1 = d_benevolentBehavior.issueOrder(d_playerMock);

    // Assert Deploy
    l_inOrder.verify(d_issueOrderServiceMock).issueDeploy(d_playerMock, "Weakistan", 5);
    assertEquals(1, l_result1.size());

    // Arrange - Round 1, Advance
    // when(d_playerMock.getAvailableReinforcements()).thenReturn(0); // This should already be set
    // if following sequence
    List<String> l_result2 = d_benevolentBehavior.issueOrder(d_playerMock); // Re-add assignment

    // Assert Advance
    l_inOrder
        .verify(d_issueOrderServiceMock)
        .issueAdvance(d_playerMock, "Fortressia", "Borderland", 9);
    assertEquals(1, l_result2.size());

    // Arrange - Round 1, Done
    List<String> l_result3 = d_benevolentBehavior.issueOrder(d_playerMock);

    // Assert Done
    assertTrue(l_result3.isEmpty());

    // Arrange - Round 2, Deploy (verify counter reset)
    when(d_playerMock.getAvailableReinforcements()).thenReturn(3);
    List<String> l_result4 = d_benevolentBehavior.issueOrder(d_playerMock); // Re-add assignment

    // Assert Deploy again
    l_inOrder
        .verify(d_issueOrderServiceMock)
        .issueDeploy(d_playerMock, "Weakistan", 3); // Verifies deploy happened again
    assertEquals(1, l_result4.size());

    // Verify no unexpected interactions happened throughout the entire sequence
    verifyNoMoreInteractions(d_issueOrderServiceMock);
  }
}
