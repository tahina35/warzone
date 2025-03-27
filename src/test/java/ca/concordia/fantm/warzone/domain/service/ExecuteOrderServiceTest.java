package ca.concordia.fantm.warzone.domain.service;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.enums.CardType;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Unit tests for {@link ExecuteOrderService}. */
@ExtendWith(MockitoExtension.class)
public class ExecuteOrderServiceTest {

  /** StubRandom returns a constant value on every {@code nextDouble()} call. */
  static class StubRandom extends Random {
    private final double d_value;

    /**
     * Constructs a StubRandom with the given constant value.
     *
     * @param p_value the constant value to return on {@code nextDouble()}
     */
    public StubRandom(double p_value) {
      this.d_value = p_value;
    }

    @Override
    public double nextDouble() {
      return d_value;
    }
  }

  /**
   * SequenceStubRandom returns a sequence of values on successive {@code nextDouble()} calls. If
   * more calls are made than values provided, the sequence cycles.
   */
  static class SequenceStubRandom extends Random {
    private final double[] d_values;
    private int d_index = 0;

    /**
     * Constructs a SequenceStubRandom with the given sequence of values.
     *
     * @param p_values the sequence of values to cycle through on {@code nextDouble()} calls
     */
    public SequenceStubRandom(double... p_values) {
      this.d_values = p_values;
    }

    @Override
    public double nextDouble() {
      double l_result = d_values[d_index];
      d_index = (d_index + 1) % d_values.length;
      return l_result;
    }
  }

  @Mock private RoundService d_roundService;

  private ExecuteOrderService d_executeOrderService;

  /** Sets up the ExecuteOrderService instance before each test. */
  @BeforeEach
  public void setUp() {
    // Using StubRandom for consistent behavior.
    d_executeOrderService =
        new ExecuteOrderService(new StubRandom(0.5), new StubRandom(0.5), d_roundService);
  }

  /** Tests for the executeDeploy method. */
  @Nested
  class ExecuteDeployTests {

    /**
     * Tests a successful deployment where the country exists, is owned by the player, and the
     * player has sufficient reinforcements.
     *
     * @throws OrderException if deployment fails unexpectedly
     */
    @Test
    public void testExecuteDeploy_Success() throws OrderException {
      int l_numReinforcements = 5;

      // Create mocks for the player and country.
      Player l_player = mock(Player.class);
      Country l_country = mock(Country.class);

      // Set up expectations.
      when(l_player.getReinforcements()).thenReturn(10);
      when(l_country.getOwner()).thenReturn(l_player);

      // Execute the deploy order.
      d_executeOrderService.executeDeploy(l_player, l_country, l_numReinforcements);

      // Verify that the country's armies were incremented and the player's reinforcements reduced.
      verify(l_country).modifyArmies(eq(l_numReinforcements));
      verify(l_player).removeReinforcements(eq(l_numReinforcements));
    }

    /** Tests that an OrderException is thrown when the player does not own the target country. */
    @Test
    public void testExecuteDeploy_CountryNotOwned() {
      int l_numReinforcements = 4;

      Player l_player = mock(Player.class);
      Player l_otherPlayer = mock(Player.class);
      when(l_player.getName()).thenReturn("Player1");

      Country l_country = mock(Country.class);
      when(l_country.getOwner()).thenReturn(l_otherPlayer);

      assertThrows(
          OrderException.class,
          () -> d_executeOrderService.executeDeploy(l_player, l_country, l_numReinforcements));
    }

    /**
     * Tests that an OrderException is thrown when the player requests more reinforcements than
     * available.
     */
    @Test
    public void testExecuteDeploy_InsufficientReinforcements() {
      int l_numReinforcements = 8;

      Player l_player = mock(Player.class);
      Country l_country = mock(Country.class);

      when(l_player.getName()).thenReturn("Player1");
      // Set the available reinforcements lower than requested.
      when(l_player.getReinforcements()).thenReturn(5);
      when(l_country.getOwner()).thenReturn(l_player);

      assertThrows(
          OrderException.class,
          () -> d_executeOrderService.executeDeploy(l_player, l_country, l_numReinforcements));
    }
  }

  /** Tests for the executeAdvance method. */
  @Nested
  class ExecuteAdvanceTests {

    /** Tests that executeAdvance fails when the player does not own the source country. */
    @Test
    void testExecuteAdvance_FailsWhenPlayerDoesNotOwnSourceCountry() {
      Player l_player = mock(Player.class);
      Country l_sourceCountry = mock(Country.class);
      Country l_destinationCountry = mock(Country.class);
      Player l_otherPlayer = mock(Player.class);

      when(l_sourceCountry.getOwner()).thenReturn(l_otherPlayer);
      when(l_sourceCountry.getName()).thenReturn("SourceCountry");
      when(l_destinationCountry.getName()).thenReturn("DestinationCountry");
      when(l_player.getName()).thenReturn("Player1");

      assertThrows(
          OrderException.class,
          () ->
              d_executeOrderService.executeAdvance(
                  l_player, l_sourceCountry, l_destinationCountry, 5));
    }

    /** Tests that executeAdvance fails when there are insufficient armies in the source country. */
    @Test
    void testExecuteAdvance_FailsWhenInsufficientArmiesInSource() {
      Player l_player = mock(Player.class);
      Country l_sourceCountry = mock(Country.class);
      Country l_destinationCountry = mock(Country.class);

      when(l_sourceCountry.getOwner()).thenReturn(l_player);
      when(l_sourceCountry.getName()).thenReturn("SourceCountry");
      when(l_destinationCountry.getName()).thenReturn("DestinationCountry");
      // Source has fewer armies than requested.
      when(l_sourceCountry.getNumArmies()).thenReturn(3);

      assertThrows(
          OrderException.class,
          () ->
              d_executeOrderService.executeAdvance(
                  l_player, l_sourceCountry, l_destinationCountry, 5));
    }

    /**
     * Tests that executeAdvance performs no combat when the destination country is owned by the
     * player.
     *
     * @throws OrderException if execution fails unexpectedly
     */
    @Test
    void testExecuteAdvance_NoCombatWhenDestinationOwned() throws OrderException {
      Player l_player = mock(Player.class);
      Country l_sourceCountry = mock(Country.class);
      Country l_destinationCountry = mock(Country.class);

      when(l_sourceCountry.getOwner()).thenReturn(l_player);
      when(l_sourceCountry.getName()).thenReturn("SourceCountry");
      when(l_sourceCountry.getNumArmies()).thenReturn(10);
      // Destination is owned by the same player.
      when(l_destinationCountry.getOwner()).thenReturn(l_player);
      when(l_destinationCountry.getName()).thenReturn("DestinationCountry");

      List<String> l_outcomes =
          d_executeOrderService.executeAdvance(l_player, l_sourceCountry, l_destinationCountry, 5);

      verify(l_sourceCountry).modifyArmies(-5);
      verify(l_destinationCountry).modifyArmies(5);

      // Verify that the outcome contains an "advanced" message and only one outcome is returned.
      assertThat(l_outcomes, hasItem(containsString("advanced")));
      assertThat(l_outcomes.size(), is(1));
    }

    /**
     * Tests that executeAdvance results in attacker victory in combat.
     *
     * @throws OrderException if execution fails unexpectedly
     */
    @Test
    void testExecuteAdvance_CombatAttackerWins() throws OrderException {
      Player l_player = mock(Player.class);
      Country l_sourceCountry = mock(Country.class);
      Country l_destinationCountry = mock(Country.class);
      Player l_enemyPlayer = mock(Player.class);

      when(l_sourceCountry.getOwner()).thenReturn(l_player);
      when(l_sourceCountry.getName()).thenReturn("SourceCountry");
      when(l_sourceCountry.getNumArmies()).thenReturn(10);
      // Destination is owned by an enemy.
      when(l_destinationCountry.getOwner()).thenReturn(l_enemyPlayer);
      when(l_destinationCountry.getName()).thenReturn("DestinationCountry");
      when(l_player.getName()).thenReturn("Player1");
      when(l_enemyPlayer.getName()).thenReturn("Enemy");

      // Let enemy country initially have 2 armies.
      when(l_destinationCountry.getNumArmies()).thenReturn(2);

      // For attacking armies: simulate two successful kills (values below 0.6) and one extra call.
      Random l_attackRandom = new SequenceStubRandom(0.5, 0.5, 0.5);
      // For defending armies: simulate failures (values above or equal to 0.7) so no attacker
      // losses.
      Random l_defendRandom = new SequenceStubRandom(0.8, 0.8);

      d_executeOrderService =
          new ExecuteOrderService(l_attackRandom, l_defendRandom, d_roundService);

      List<String> l_outcomes =
          d_executeOrderService.executeAdvance(l_player, l_sourceCountry, l_destinationCountry, 3);

      verify(l_sourceCountry).modifyArmies(-3);
      // Attacker wins: destination country is updated.
      verify(l_destinationCountry).setArmies(3);
      verify(l_destinationCountry).setOwner(l_player);
      verify(l_player).setAsRoundConqueror();
      verify(l_enemyPlayer, never()).setAsRoundConqueror();

      // Outcome messages: initial advance, skirmish, and conquest.
      assertThat(l_outcomes.size(), is(3));
      assertThat(l_outcomes.getLast(), containsString("conquered"));
    }

    /**
     * Tests that executeAdvance results in defender victory in combat.
     *
     * @throws OrderException if execution fails unexpectedly
     */
    @Test
    void testExecuteAdvance_CombatDefenderWins() throws OrderException {
      Player l_player = mock(Player.class);
      Country l_sourceCountry = mock(Country.class);
      Country l_destinationCountry = mock(Country.class);
      Player l_enemyPlayer = mock(Player.class);

      when(l_sourceCountry.getOwner()).thenReturn(l_player);
      when(l_sourceCountry.getName()).thenReturn("SourceCountry");
      when(l_sourceCountry.getNumArmies()).thenReturn(10);
      when(l_destinationCountry.getOwner()).thenReturn(l_enemyPlayer);
      when(l_destinationCountry.getName()).thenReturn("DestinationCountry");
      when(l_player.getName()).thenReturn("Player1");
      when(l_enemyPlayer.getName()).thenReturn("Enemy");

      // Let enemy country initially have 5 armies.
      when(l_destinationCountry.getNumArmies()).thenReturn(5);

      // For attacking armies: simulate failures (values above 0.6) so no defender is killed.
      Random l_attackRandom = new SequenceStubRandom(0.7, 0.7, 0.7);
      // For defending armies: simulate three successful kills (values below 0.7) to eliminate all
      // attackers.
      Random l_defendRandom = new SequenceStubRandom(0.5, 0.5, 0.5);

      d_executeOrderService =
          new ExecuteOrderService(l_attackRandom, l_defendRandom, d_roundService);

      List<String> l_outcomes =
          d_executeOrderService.executeAdvance(l_player, l_sourceCountry, l_destinationCountry, 3);

      verify(l_sourceCountry).modifyArmies(-3);
      // Defender wins: destination country armies remain.
      verify(l_destinationCountry).setArmies(5);
      verify(l_player, never()).setAsRoundConqueror();
      verify(l_enemyPlayer, never()).setAsRoundConqueror();

      // Outcome messages: initial advance, skirmish, and defender victory.
      assertThat(l_outcomes.size(), is(3));
      assertThat(l_outcomes.getLast(), containsString("repelled"));
    }

    /**
     * Tests that executeAdvance results in mutual destruction in combat.
     *
     * @throws OrderException if execution fails unexpectedly
     */
    @Test
    void testExecuteAdvance_CombatMutualDestruction() throws OrderException {
      Player l_player = mock(Player.class);
      Country l_sourceCountry = mock(Country.class);
      Country l_destinationCountry = mock(Country.class);
      Player l_enemyPlayer = mock(Player.class);

      when(l_sourceCountry.getOwner()).thenReturn(l_player);
      when(l_sourceCountry.getName()).thenReturn("SourceCountry");
      when(l_sourceCountry.getNumArmies()).thenReturn(10);
      when(l_destinationCountry.getOwner()).thenReturn(l_enemyPlayer);
      when(l_destinationCountry.getName()).thenReturn("DestinationCountry");
      when(l_player.getName()).thenReturn("Player1");
      when(l_enemyPlayer.getName()).thenReturn("Enemy");

      // Let enemy country have 1 army.
      when(l_destinationCountry.getNumArmies()).thenReturn(1);

      // For attacker: simulate one successful kill (value below 0.6).
      Random l_attackRandom = new SequenceStubRandom(0.5);
      // For defender: simulate one successful kill (value below 0.7).
      Random l_defendRandom = new SequenceStubRandom(0.5);

      d_executeOrderService =
          new ExecuteOrderService(l_attackRandom, l_defendRandom, d_roundService);

      List<String> l_outcomes =
          d_executeOrderService.executeAdvance(l_player, l_sourceCountry, l_destinationCountry, 1);

      verify(l_sourceCountry).modifyArmies(-1);
      // In mutual destruction, destination armies are set to 0.
      verify(l_destinationCountry).setArmies(0);

      // Outcome messages: initial advance, skirmish, and mutual destruction.
      assertThat(l_outcomes.size(), is(3));
      assertThat(l_outcomes.getLast(), containsString("Mutual destruction"));
    }
  }

  /** Tests for the executeAirlift method. */
  @Nested
  class ExecuteAirliftTests {

    /** Tests a successful airlift where the player owns both countries and has enough armies. */
    @Test
    void testExecuteAirlift_Success() throws OrderException {
      Player l_player = mock(Player.class);
      Country l_sourceCountry = mock(Country.class);
      Country l_destinationCountry = mock(Country.class);

      when(l_player.getName()).thenReturn("Player1");
      when(l_sourceCountry.getOwner()).thenReturn(l_player);
      when(l_sourceCountry.getName()).thenReturn("SourceCountry");
      when(l_sourceCountry.getNumArmies()).thenReturn(10);
      when(l_destinationCountry.getOwner()).thenReturn(l_player);
      when(l_destinationCountry.getName()).thenReturn("DestinationCountry");

      List<String> l_outcomes =
          d_executeOrderService.executeAirlift(l_player, l_sourceCountry, l_destinationCountry, 5);

      verify(l_sourceCountry).modifyArmies(-5);
      verify(l_destinationCountry).modifyArmies(5);

      assertThat(l_outcomes, hasSize(1));
      assertThat(l_outcomes.get(0), containsString("successfully airlifted 5 armies"));
    }

    /** Tests that executeAirlift fails when the player does not own the source country. */
    @Test
    void testExecuteAirlift_FailsWhenPlayerDoesNotOwnSourceCountry() {
      Player l_player = mock(Player.class);
      Player l_otherPlayer = mock(Player.class);
      Country l_sourceCountry = mock(Country.class);
      Country l_destinationCountry = mock(Country.class);

      when(l_player.getName()).thenReturn("Player1");
      when(l_sourceCountry.getOwner()).thenReturn(l_otherPlayer);
      when(l_sourceCountry.getName()).thenReturn("SourceCountry");

      assertThrows(
          OrderException.class,
          () ->
              d_executeOrderService.executeAirlift(
                  l_player, l_sourceCountry, l_destinationCountry, 5));
    }

    /** Tests that executeAirlift fails when the player does not own the destination country. */
    @Test
    void testExecuteAirlift_FailsWhenPlayerDoesNotOwnDestinationCountry() {
      Player l_player = mock(Player.class);
      Player l_otherPlayer = mock(Player.class);
      Country l_sourceCountry = mock(Country.class);
      Country l_destinationCountry = mock(Country.class);

      when(l_player.getName()).thenReturn("Player1");
      when(l_sourceCountry.getOwner()).thenReturn(l_player);
      when(l_sourceCountry.getName()).thenReturn("SourceCountry");
      when(l_destinationCountry.getOwner()).thenReturn(l_otherPlayer);
      when(l_destinationCountry.getName()).thenReturn("DestinationCountry");

      assertThrows(
          OrderException.class,
          () ->
              d_executeOrderService.executeAirlift(
                  l_player, l_sourceCountry, l_destinationCountry, 5));
    }

    /** Tests that executeAirlift fails when there are insufficient armies in the source country. */
    @Test
    void testExecuteAirlift_FailsWhenInsufficientArmies() {
      Player l_player = mock(Player.class);
      Country l_sourceCountry = mock(Country.class);
      Country l_destinationCountry = mock(Country.class);

      when(l_player.getName()).thenReturn("Player1");
      when(l_sourceCountry.getOwner()).thenReturn(l_player);
      when(l_sourceCountry.getName()).thenReturn("SourceCountry");
      when(l_sourceCountry.getNumArmies()).thenReturn(3);
      when(l_destinationCountry.getOwner()).thenReturn(l_player);
      when(l_destinationCountry.getName()).thenReturn("DestinationCountry");

      assertThrows(
          OrderException.class,
          () ->
              d_executeOrderService.executeAirlift(
                  l_player, l_sourceCountry, l_destinationCountry, 5));
    }
  }

  @Nested
  class ExecuteBombTests {

    /** Tests a successful bomb execution that halves the target country's armies. */
    @Test
    void testExecuteBomb_Success() throws OrderException {
      Player l_player = mock(Player.class);
      Player l_targetOwner = mock(Player.class);
      Country l_targetCountry = mock(Country.class);
      Country l_adjacentCountry = mock(Country.class);

      when(l_player.getName()).thenReturn("Player1");
      when(l_targetCountry.getOwner()).thenReturn(l_targetOwner);
      when(l_targetCountry.getName()).thenReturn("TargetCountry");
      when(l_targetCountry.getNumArmies()).thenReturn(10);
      when(d_roundService.existsCeasefire(l_player, l_targetOwner)).thenReturn(false);
      when(l_adjacentCountry.getOwner()).thenReturn(l_player);
      when(l_targetCountry.getNeighbors()).thenReturn(Set.of(l_adjacentCountry));

      List<String> l_outcomes = d_executeOrderService.executeBomb(l_player, l_targetCountry);

      verify(l_player).removeCard(CardType.BOMB);
      verify(l_targetCountry).modifyArmies(-5); // Half of 10 armies removed

      assertThat(l_outcomes, hasSize(1));
      assertThat(l_outcomes.get(0), is("Player1 has bombed country TargetCountry"));
    }

    /** Tests that executeBomb fails when the player tries to bomb their own country. */
    @Test
    void testExecuteBomb_FailsWhenTargetIsOwnedByPlayer() {
      Player l_player = mock(Player.class);
      Country l_targetCountry = mock(Country.class);

      when(l_targetCountry.getOwner()).thenReturn(l_player);

      OrderException thrown =
          assertThrows(
              OrderException.class,
              () -> d_executeOrderService.executeBomb(l_player, l_targetCountry));

      assertThat(thrown.getMessage(), is("Can't bomb owned Country!"));
    }

    /** Tests that executeBomb fails when a ceasefire is in effect between the two players. */
    @Test
    void testExecuteBomb_FailsWhenCeasefireExists() {
      Player l_player = mock(Player.class);
      Player l_targetOwner = mock(Player.class);
      Country l_targetCountry = mock(Country.class);
      Country l_adjacentCountry = mock(Country.class);
      when(l_player.getName()).thenReturn("Player1");
      when(l_targetOwner.getName()).thenReturn("TargetOwner");
      when(l_targetCountry.getOwner()).thenReturn(l_targetOwner);
      when(l_targetCountry.getName()).thenReturn("TargetCountry");
      when(d_roundService.existsCeasefire(l_player, l_targetOwner)).thenReturn(true);
      when(l_adjacentCountry.getOwner()).thenReturn(l_player);
      when(l_targetCountry.getNeighbors()).thenReturn(Set.of(l_adjacentCountry));

      OrderException thrown =
          assertThrows(
              OrderException.class,
              () -> d_executeOrderService.executeBomb(l_player, l_targetCountry));

      assertThat(
          thrown.getMessage(),
          is(
              "Player1 failed to bomb TargetCountry: A ceasefire is in effect between Player1 and target owner TargetOwner"));
    }
  }

  /** Tests for the executing blockade method. */
  @Nested
  class ExecuteBlockadeTests {

    /** Tests a successful blockade where the player owns the country and has the necessary card. */
    @Test
    void testExecuteBlockade_Success() throws OrderException {
      Player l_player = mock(Player.class);
      Country l_country = mock(Country.class);

      int numberOfArmies = 5;

      when(l_country.getOwner()).thenReturn(l_player);
      when(l_player.hasAvailableCard(CardType.BLOCKADE)).thenReturn(true);
      when(l_country.getNumArmies()).thenReturn(numberOfArmies);

      List<String> l_outcomes = d_executeOrderService.executeBlockade(l_player, l_country);

      verify(l_country).setArmies(numberOfArmies * 3);
      verify(l_player).removeCard(CardType.BLOCKADE);
      verify(l_player).removeCountry(l_country);

      assertThat(l_outcomes, hasSize(1));
    }

    /** Tests that blockade fails when the player does not own the country. */
    @Test
    void testExecuteAirlift_FailsWhenPlayerDoesNotOwnSourceCountry() {
      Player l_player = mock(Player.class);
      Country l_country = mock(Country.class);

      assertThrows(
          OrderException.class, () -> d_executeOrderService.executeBlockade(l_player, l_country));
    }

    /** Tests that blockade fails when the player does not have the blockade card. */
    @Test
    void testExecuteAirlift_FailsWhenPlayerDoesNotOwnDestinationCountry() {
      Player l_player = mock(Player.class);
      Country l_country = mock(Country.class);
      when(l_player.hasAvailableCard(CardType.BLOCKADE)).thenReturn(false);

      assertThrows(
          OrderException.class, () -> d_executeOrderService.executeBlockade(l_player, l_country));
    }
  }
}
