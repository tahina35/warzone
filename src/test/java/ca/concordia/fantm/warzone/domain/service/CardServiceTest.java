package ca.concordia.fantm.warzone.domain.service;

import static org.mockito.Mockito.*;

import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the CardService class. Tests focus on verifying the functionality of awarding
 * cards, not the exact output messages.
 */
public class CardServiceTest {
  /** Default constructor for CardServiceTest. */
  public CardServiceTest() {}

  /** The instance of {@link GameplayStorage} for managing player storage in a gameplay session. */
  private GameplayStorage d_gameplayStorage;

  /** The instance of {@link CardsService} responsible for awarding cards to players. */
  private CardsService d_cardService;

  /** Sets up the test environment before each test case. */
  @BeforeEach
  void setUp() {
    d_gameplayStorage = mock(GameplayStorage.class);
    d_cardService = new CardsService(d_gameplayStorage);
  }

  /**
   * Test case where a player has countries but no continents. Verifies that the correct number of
   * reinforcements are assigned based on the number of countries.
   */
  @Test
  void assignReinforcements_ShouldAwardCard_WhenPlayerHasConqueredACountry() {
    Player l_player1 = mock(Player.class);
    Player l_player2 = mock(Player.class);

    when(d_gameplayStorage.getPlayers()).thenReturn(List.of(l_player1, l_player2));

    d_cardService.awardCards();

    verify(l_player1).grantCardIfConquered();
    verify(l_player2).grantCardIfConquered();
  }
}
