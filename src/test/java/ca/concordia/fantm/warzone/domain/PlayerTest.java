package ca.concordia.fantm.warzone.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the {@link Player} class.
 *
 * <p>This class contains tests to validate the behavior of the {@link Player} methods
 */
public class PlayerTest {
  /** A player */
  private Player l_player;

  /**
   * Initializes a new player instance before each test. This method is annotated with {@link
   * BeforeEach} to ensure that a fresh player object is created for each test.
   */
  @BeforeEach
  void setUp() {
    l_player = new Player("TestPlayer");
  }

  /**
   * Tests the scenario where the player has conquered and should be granted a card.
   *
   * <p>The test sets the player as a round conqueror, calls {@link Player#grantCardIfConquered()},
   * and asserts that a card is granted and added to the player's collection.
   */
  @Test
  void testGrantCardIfConquered_WhenConquered_ShouldReturnCard() {

    l_player.setAsRoundConqueror();

    Card awardedCard = l_player.grantCardIfConquered();

    assertNotNull(awardedCard, "Expected a card to be granted when the player has conquered.");
    assertTrue(
        l_player.hasAvailableCard(awardedCard.getType()),
        "The awarded card should be added to the player's collection.");
  }

  /**
   * Tests the scenario where the player has not conquered and should not be granted a card.
   *
   * <p>The test calls {@link Player#grantCardIfConquered()} without setting the player as a
   * conqueror, and asserts that no card is granted and that the player's card collection remains
   * empty.
   */
  @Test
  void testGrantCardIfConquered_WhenNotConquered_ShouldReturnNull() {
    // Act
    Card awardedCard = l_player.grantCardIfConquered();

    // Assert
    assertNull(awardedCard, "Expected null since the player did not conquer this round.");
    assertTrue(l_player.getCards().isEmpty(), "The player's card collection should remain empty.");
  }

  /**
   * Tests that the player's conqueror status is reset after granting a card.
   *
   * <p>The test ensures that when the player is marked as a conqueror, grants a card, and then
   * checks the player's status, the conqueror flag is reset to {@code false}.
   */
  @Test
  void testGrantCardIfConquered_ResetsConquerorStatus() {
    l_player.setAsRoundConqueror();

    l_player.grantCardIfConquered();

    assertFalse(
        l_player.isRoundConqueror(),
        "The player's conquered status should be reset after granting a card.");
  }
}
