package ca.concordia.fantm.warzone.domain.service;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ca.concordia.fantm.warzone.domain.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Unit tests for {@link RoundService}. */
public class RoundServiceTest {

  /** The RoundService instance under test. */
  private RoundService d_roundService;

  /** Initializes the test environment before each test. */
  @BeforeEach
  public void setUp() {
    d_roundService = RoundService.getInstance();
    // Reset ceasefires by processing the end of round.
    d_roundService.handleEndOfRound();
  }

  /** Verifies that registering a ceasefire works and its existence is confirmed. */
  @Test
  public void testRegisterCeasefireAndExistsCeasefire() {
    Player p_player1 = mock(Player.class);
    Player p_player2 = mock(Player.class);
    when(p_player1.getName()).thenReturn("Alice");
    when(p_player2.getName()).thenReturn("Bob");

    d_roundService.registerCeasefire(p_player1, p_player2);
    assertThat(d_roundService.existsCeasefire(p_player1, p_player2), is(true));
    assertThat(d_roundService.existsCeasefire(p_player2, p_player1), is(true));
  }

  /** Verifies that existsCeasefire returns false when no ceasefire is registered. */
  @Test
  public void testExistsCeasefireWhenNotRegistered() {
    Player p_player1 = mock(Player.class);
    Player p_player2 = mock(Player.class);
    when(p_player1.getName()).thenReturn("Alice");
    when(p_player2.getName()).thenReturn("Bob");

    assertThat(d_roundService.existsCeasefire(p_player1, p_player2), is(false));
  }

  /** Verifies that handleEndOfRound clears all registered ceasefires. */
  @Test
  public void testHandleEndOfRoundClearsCeasefires() {
    Player p_player1 = mock(Player.class);
    Player p_player2 = mock(Player.class);
    Player p_player3 = mock(Player.class);
    Player p_player4 = mock(Player.class);
    when(p_player1.getName()).thenReturn("Alice");
    when(p_player2.getName()).thenReturn("Bob");
    when(p_player3.getName()).thenReturn("Charlie");
    when(p_player4.getName()).thenReturn("Dave");

    d_roundService.registerCeasefire(p_player1, p_player2);
    d_roundService.registerCeasefire(p_player3, p_player4);
    d_roundService.handleEndOfRound();

    assertThat(d_roundService.existsCeasefire(p_player1, p_player2), is(false));
  }

  /** Verifies that registering a ceasefire with a null player throws an exception. */
  @Test
  public void testRegisterCeasefireWithNullPlayer() {
    Player p_player = mock(Player.class);
    assertThrows(
        IllegalArgumentException.class, () -> d_roundService.registerCeasefire(null, p_player));
    assertThrows(
        IllegalArgumentException.class, () -> d_roundService.registerCeasefire(p_player, null));
  }

  /** Verifies that existsCeasefire with a null player throws an exception. */
  @Test
  public void testExistsCeasefireWithNullPlayer() {
    Player p_player = mock(Player.class);
    assertThrows(
        IllegalArgumentException.class, () -> d_roundService.existsCeasefire(null, p_player));
    assertThrows(
        IllegalArgumentException.class, () -> d_roundService.existsCeasefire(p_player, null));
  }
}
