package ca.concordia.fantm.warzone.domain.service;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.exceptions.GameplayException;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Unit tests for {@link RoundService}. */
@ExtendWith(MockitoExtension.class)
public class RoundServiceTest {

  @Mock GameplayService d_gameplayService;

  /** The RoundService instance under test. */
  private RoundService d_roundService;

  /** Initializes the test environment before each test. */
  @BeforeEach
  public void setUp() {
    d_roundService = new RoundService(d_gameplayService);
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

    when(d_gameplayService.getPlayers())
        .thenReturn(List.of(p_player1, p_player2, p_player3, p_player4));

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

  /** Verifies that existsCeasefire with a null player returns false. */
  @Test
  public void testExistsCeasefireWithNullPlayer() {
    Player p_player = mock(Player.class);
    assertThat(d_roundService.existsCeasefire(null, p_player), is(false));
    assertThat(d_roundService.existsCeasefire(p_player, null), is(false));
  }

  /**
   * Verifies that during end-of-round processing, any player with no countries is considered
   * defeated, removed via the gameplay service, and a corresponding message is generated.
   *
   * @throws GameplayException ...
   */
  @Test
  public void testHandleEndOfRoundRemovesDefeatedPlayers() throws GameplayException {
    Player l_defeatedPlayer = mock(Player.class);
    Player l_survivingPlayer = mock(Player.class);

    when(l_defeatedPlayer.getName()).thenReturn("Alice");

    // Defeated player has no countries, whereas surviving player has at least one.
    when(l_defeatedPlayer.getCountries()).thenReturn(Set.of());
    when(l_survivingPlayer.getCountries()).thenReturn(Set.of(mock(Country.class)));

    when(d_gameplayService.getPlayers()).thenReturn(List.of(l_defeatedPlayer, l_survivingPlayer));

    d_roundService.handleEndOfRound();

    verify(d_gameplayService).removePlayer("Alice");
    verify(d_gameplayService, never()).removePlayer("Bob");
  }

  /**
   * Verifies that when only one player remains, the game is considered over and that player is
   * declared the winner.
   */
  @Test
  public void testGameOverAndGameWinnerWhenOnePlayerRemains() {
    Player l_winner = mock(Player.class);
    when(d_gameplayService.getPlayers()).thenReturn(List.of(l_winner));

    // Verify that the game is over and that the winner is correctly returned.
    assertThat(d_roundService.isGameOver(), is(true));
    assertThat(d_roundService.getGameWinner(), is(l_winner));
  }

  /** Verifies that when multiple players remain, the game is not over and no winner is declared. */
  @Test
  public void testGameNotOverAndNoWinnerWhenMultiplePlayersRemain() {
    Player l_player1 = mock(Player.class);
    Player l_player2 = mock(Player.class);

    when(d_gameplayService.getPlayers()).thenReturn(List.of(l_player1, l_player2));

    // Verify that the game is not over and no single winner is declared.
    assertThat(d_roundService.isGameOver(), is(false));
    assertThat(d_roundService.getGameWinner(), is(nullValue()));
  }

  @Test
  void handleEndOfRound_ShouldAwardCard_WhenPlayerHasConqueredACountry() {
    Player l_player1 = mock(Player.class);
    Player l_player2 = mock(Player.class);

    when(d_gameplayService.getPlayers()).thenReturn(List.of(l_player1, l_player2));

    d_roundService.handleEndOfRound();

    verify(l_player1).grantCardIfConquered();
    verify(l_player2).grantCardIfConquered();
  }
}
