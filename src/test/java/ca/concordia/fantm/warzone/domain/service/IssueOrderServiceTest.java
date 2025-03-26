package ca.concordia.fantm.warzone.domain.service;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import ca.concordia.fantm.warzone.domain.Card;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.enums.CardType;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import ca.concordia.fantm.warzone.domain.order.AdvanceOrder;
import ca.concordia.fantm.warzone.domain.order.AirliftOrder;
import ca.concordia.fantm.warzone.domain.order.BombOrder;
import ca.concordia.fantm.warzone.domain.order.BlockadeOrder;
import ca.concordia.fantm.warzone.domain.order.DeployOrder;
import ca.concordia.fantm.warzone.domain.order.DiplomacyOrder;
import ca.concordia.fantm.warzone.domain.order.Order;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** Unit tests for {@link IssueOrderService}. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.STRICT_STUBS)
public class IssueOrderServiceTest {

  /** Mocked gameplay storage. */
  @Mock private GameplayStorage d_gameplayStorage;

  /** Mocked game map. */
  @Mock private GameMap d_gameMap;

  /** Generic mocked country. */
  @Mock private Country d_country;

  /** Mocked source country for advance orders. */
  @Mock private Country d_sourceCountry;

  /** Mocked destination country for advance orders. */
  @Mock private Country d_destinationCountry;

  /** Mocked player. */
  @Mock private Player d_player;

  /** The IssueOrderService instance under test. */
  private IssueOrderService d_issueOrderService;

  /** Initializes test fixture. */
  @BeforeEach
  public void setUp() {
    lenient().when(d_gameplayStorage.getGameMap()).thenReturn(d_gameMap);
    d_issueOrderService = new IssueOrderService(d_gameplayStorage);
  }

  /** Tests for deploy order issuance. */
  @Nested
  class DeployOrderTests {

    /**
     * Verifies that a deploy order is successfully issued when the country exists, is owned by the
     * player, and sufficient reinforcements are available.
     *
     * @throws OrderException if order issuance fails unexpectedly
     */
    @Test
    public void testIssueDeploy_Success() throws OrderException {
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

    /** Verifies that issuing a deploy order for a non-existent country throws an OrderException. */
    @Test
    public void testIssueDeploy_NonExistentCountry() {
      Player l_player = new Player("Player1");
      l_player.addReinforcements(10);
      when(d_gameMap.getCountry("NonExistentCountry")).thenReturn(null);

      assertThrows(
          OrderException.class,
          () -> d_issueOrderService.issueDeploy(l_player, "NonExistentCountry", 5));
    }

    /**
     * Verifies that issuing a deploy order for a country not owned by the player throws an
     * OrderException.
     */
    @Test
    public void testIssueDeploy_CountryNotOwned() {
      Player l_player = new Player("Player1");
      l_player.addReinforcements(10);
      Player l_owner = new Player("Owner");
      when(d_gameMap.getCountry("CountryA")).thenReturn(d_country);
      when(d_country.getOwner()).thenReturn(l_owner);

      assertThrows(
          OrderException.class, () -> d_issueOrderService.issueDeploy(l_player, "CountryA", 5));
    }

    /**
     * Verifies that issuing a deploy order with insufficient reinforcements throws an
     * OrderException.
     */
    @Test
    public void testIssueDeploy_InsufficientReinforcements() {
      Player l_player = new Player("Player1");
      // Insufficient reinforcements.
      l_player.addReinforcements(3);
      when(d_gameMap.getCountry("CountryA")).thenReturn(d_country);
      when(d_country.getOwner()).thenReturn(l_player);

      assertThrows(
          OrderException.class, () -> d_issueOrderService.issueDeploy(l_player, "CountryA", 5));
    }
  }

  /** Tests for advance order issuance. */
  @Nested
  class AdvanceOrderTests {

    /**
     * Verifies that a valid advance order is issued.
     *
     * @throws OrderException if order issuance fails unexpectedly
     */
    @Test
    public void testIssueAdvance_Success() throws OrderException {
      String l_sourceCountryName = "SourceCountry";
      String l_destinationCountryName = "DestinationCountry";
      int l_numArmies = 3;

      when(d_gameMap.getCountry(l_sourceCountryName)).thenReturn(d_sourceCountry);
      when(d_gameMap.getCountry(l_destinationCountryName)).thenReturn(d_destinationCountry);
      when(d_sourceCountry.getOwner()).thenReturn(d_player);
      when(d_sourceCountry.getNumArmies()).thenReturn(5);
      when(d_sourceCountry.getNeighbors()).thenReturn(Set.of(d_destinationCountry));

      d_issueOrderService.issueAdvance(
          d_player, l_sourceCountryName, l_destinationCountryName, l_numArmies);

      ArgumentCaptor<Order> l_orderCaptor = ArgumentCaptor.forClass(Order.class);
      verify(d_player).issueOrder(l_orderCaptor.capture());
      Order l_issuedOrder = l_orderCaptor.getValue();
      assertThat(l_issuedOrder, instanceOf(AdvanceOrder.class));
    }

    /** Verifies that an advance order fails when the source country does not exist. */
    @Test
    public void testIssueAdvance_SourceCountryNotFound() {
      String l_sourceCountryName = "NonExistingSource";
      String l_destinationCountryName = "DestinationCountry";
      int l_numArmies = 3;

      when(d_gameMap.getCountry(l_sourceCountryName)).thenReturn(null);

      assertThrows(
          OrderException.class,
          () ->
              d_issueOrderService.issueAdvance(
                  d_player, l_sourceCountryName, l_destinationCountryName, l_numArmies));
    }

    /** Verifies that an advance order fails when the source country is not owned by the player. */
    @Test
    public void testIssueAdvance_SourceCountryNotOwnedByPlayer() {
      String l_sourceCountryName = "SourceCountry";
      String l_destinationCountryName = "DestinationCountry";
      int l_numArmies = 3;

      when(d_gameMap.getCountry(l_sourceCountryName)).thenReturn(d_sourceCountry);
      // Simulate source country's owner is different.
      Player l_otherPlayer = mock(Player.class);
      when(d_sourceCountry.getOwner()).thenReturn(l_otherPlayer);

      assertThrows(
          OrderException.class,
          () ->
              d_issueOrderService.issueAdvance(
                  d_player, l_sourceCountryName, l_destinationCountryName, l_numArmies));
    }

    /** Verifies that an advance order fails when the destination country does not exist. */
    @Test
    public void testIssueAdvance_DestinationCountryNotFound() {
      String l_sourceCountryName = "SourceCountry";
      String l_destinationCountryName = "NonExistingDestination";
      int l_numArmies = 3;

      when(d_gameMap.getCountry(l_sourceCountryName)).thenReturn(d_sourceCountry);
      when(d_sourceCountry.getOwner()).thenReturn(d_player);
      when(d_gameMap.getCountry(l_destinationCountryName)).thenReturn(null);

      assertThrows(
          OrderException.class,
          () ->
              d_issueOrderService.issueAdvance(
                  d_player, l_sourceCountryName, l_destinationCountryName, l_numArmies));
    }

    /** Verifies that an advance order fails when the destination country is not a neighbor. */
    @Test
    public void testIssueAdvance_DestinationNotNeighbor() {
      String l_sourceCountryName = "SourceCountry";
      String l_destinationCountryName = "NonNeighborCountry";
      int l_numArmies = 3;

      when(d_gameMap.getCountry(l_sourceCountryName)).thenReturn(d_sourceCountry);
      when(d_gameMap.getCountry(l_destinationCountryName)).thenReturn(d_destinationCountry);
      when(d_sourceCountry.getOwner()).thenReturn(d_player);
      when(d_sourceCountry.getNeighbors()).thenReturn(Set.of());

      assertThrows(
          OrderException.class,
          () ->
              d_issueOrderService.issueAdvance(
                  d_player, l_sourceCountryName, l_destinationCountryName, l_numArmies));
    }

    /**
     * Verifies that an advance order fails when the number of armies to advance is less than or
     * equal to zero.
     */
    @Test
    public void testIssueAdvance_NumArmiesLessThanOrEqualToZero() {
      String l_sourceCountryName = "SourceCountry";
      String l_destinationCountryName = "DestinationCountry";
      int l_numArmies = 0;

      when(d_gameMap.getCountry(l_sourceCountryName)).thenReturn(d_sourceCountry);
      when(d_sourceCountry.getOwner()).thenReturn(d_player);
      when(d_gameMap.getCountry(l_destinationCountryName)).thenReturn(d_destinationCountry);

      assertThrows(
          OrderException.class,
          () ->
              d_issueOrderService.issueAdvance(
                  d_player, l_sourceCountryName, l_destinationCountryName, l_numArmies));
    }

    /** Verifies that an advance order fails when the source country has insufficient armies. */
    @Test
    public void testIssueAdvance_InsufficientArmies() {
      String l_sourceCountryName = "SourceCountry";
      String l_destinationCountryName = "DestinationCountry";
      int l_numArmies = 10;
      int l_availableArmies = 5;

      when(d_gameMap.getCountry(l_sourceCountryName)).thenReturn(d_sourceCountry);
      when(d_sourceCountry.getOwner()).thenReturn(d_player);
      when(d_sourceCountry.getNumArmies()).thenReturn(l_availableArmies);
      when(d_gameMap.getCountry(l_destinationCountryName)).thenReturn(d_destinationCountry);
      when(d_sourceCountry.getNeighbors()).thenReturn(Set.of(d_destinationCountry));

      assertThrows(
          OrderException.class,
          () ->
              d_issueOrderService.issueAdvance(
                  d_player, l_sourceCountryName, l_destinationCountryName, l_numArmies));
    }
  }

  /** Tests for airlift order issuance. */
  @Nested
  class AirliftOrderTests {

    /**
     * Verifies that a valid airlift order is issued.
     *
     * @throws OrderException if order issuance fails unexpectedly
     */
    @Test
    public void testIssueAirlift_Success() throws OrderException {
      String l_sourceCountryName = "SourceCountry";
      String l_destinationCountryName = "DestinationCountry";
      int l_numArmies = 5;

      when(d_gameMap.getCountry(l_sourceCountryName)).thenReturn(d_sourceCountry);
      when(d_gameMap.getCountry(l_destinationCountryName)).thenReturn(d_destinationCountry);
      when(d_sourceCountry.getOwner()).thenReturn(d_player);
      when(d_sourceCountry.getNumArmies()).thenReturn(10); // Sufficient armies
      when(d_player.getCards()).thenReturn(List.of(new Card(CardType.AIRLIFT)));

      d_issueOrderService.issueAirlift(
          d_player, l_sourceCountryName, l_destinationCountryName, l_numArmies);

      ArgumentCaptor<Order> l_orderCaptor = ArgumentCaptor.forClass(Order.class);
      verify(d_player).issueOrder(l_orderCaptor.capture());
      Order l_issuedOrder = l_orderCaptor.getValue();
      assertThat(l_issuedOrder, instanceOf(AirliftOrder.class));
    }

    /** Verifies that an airlift order fails when the source country does not exist. */
    @Test
    public void testIssueAirlift_SourceCountryNotFound() {
      String l_sourceCountryName = "NonExistingSource";
      String l_destinationCountryName = "DestinationCountry";
      int l_numArmies = 5;

      when(d_gameMap.getCountry(l_sourceCountryName)).thenReturn(null);

      assertThrows(
          OrderException.class,
          () ->
              d_issueOrderService.issueAirlift(
                  d_player, l_sourceCountryName, l_destinationCountryName, l_numArmies));
    }

    /** Verifies that an airlift order fails when the source country is not owned by the player. */
    @Test
    public void testIssueAirlift_SourceCountryNotOwnedByPlayer() {
      String l_sourceCountryName = "SourceCountry";
      String l_destinationCountryName = "DestinationCountry";
      int l_numArmies = 5;

      when(d_gameMap.getCountry(l_sourceCountryName)).thenReturn(d_sourceCountry);

      assertThrows(
          OrderException.class,
          () ->
              d_issueOrderService.issueAirlift(
                  d_player, l_sourceCountryName, l_destinationCountryName, l_numArmies));
    }

    /** Verifies that an airlift order fails when the destination country does not exist. */
    @Test
    public void testIssueAirlift_DestinationCountryNotFound() {
      String l_sourceCountryName = "SourceCountry";
      String l_destinationCountryName = "NonExistingDestination";
      int l_numArmies = 5;

      when(d_gameMap.getCountry(l_sourceCountryName)).thenReturn(d_sourceCountry);

      assertThrows(
          OrderException.class,
          () ->
              d_issueOrderService.issueAirlift(
                  d_player, l_sourceCountryName, l_destinationCountryName, l_numArmies));
    }

    /** Verifies that an airlift order fails when the player does not have an airlift card. */
    @Test
    public void testIssueAirlift_NoAirliftCard() {
      String l_sourceCountryName = "SourceCountry";
      String l_destinationCountryName = "DestinationCountry";
      int l_numArmies = 5;

      when(d_gameMap.getCountry(l_sourceCountryName)).thenReturn(d_sourceCountry);
      when(d_player.getCards()).thenReturn(List.of());

      assertThrows(
          OrderException.class,
          () ->
              d_issueOrderService.issueAirlift(
                  d_player, l_sourceCountryName, l_destinationCountryName, l_numArmies));
    }

    /**
     * Verifies that an airlift order fails when the number of armies is less than or equal to zero.
     */
    @Test
    public void testIssueAirlift_NumArmiesLessThanOrEqualToZero() {
      String l_sourceCountryName = "SourceCountry";
      String l_destinationCountryName = "DestinationCountry";
      int l_numArmies = 0;

      when(d_gameMap.getCountry(l_sourceCountryName)).thenReturn(d_sourceCountry);
      when(d_gameMap.getCountry(l_destinationCountryName)).thenReturn(d_destinationCountry);
      when(d_sourceCountry.getOwner()).thenReturn(d_player);
      when(d_player.getCards()).thenReturn(List.of(new Card(CardType.AIRLIFT)));

      assertThrows(
          OrderException.class,
          () ->
              d_issueOrderService.issueAirlift(
                  d_player, l_sourceCountryName, l_destinationCountryName, l_numArmies));
    }

    /** Verifies that an airlift order fails when the source country has insufficient armies. */
    @Test
    public void testIssueAirlift_InsufficientArmies() {
      String l_sourceCountryName = "SourceCountry";
      String l_destinationCountryName = "DestinationCountry";
      int l_numArmies = 10;
      int l_availableArmies = 5;

      when(d_gameMap.getCountry(l_sourceCountryName)).thenReturn(d_sourceCountry);
      when(d_gameMap.getCountry(l_destinationCountryName)).thenReturn(d_destinationCountry);
      when(d_sourceCountry.getOwner()).thenReturn(d_player);
      when(d_sourceCountry.getNumArmies()).thenReturn(l_availableArmies);
      when(d_player.getCards()).thenReturn(List.of(new Card(CardType.AIRLIFT)));

      assertThrows(
          OrderException.class,
          () ->
              d_issueOrderService.issueAirlift(
                  d_player, l_sourceCountryName, l_destinationCountryName, l_numArmies));
    }
  }

  /** Tests for diplomacy order issuance */
  @Nested
  class DiplomacyOrderTests {

    /** Verifies that a diplomacy order is successfully issued when the target player is found. */
    @Test
    public void testIssueDiplomacy_Success() throws OrderException {
      when(d_player.getName()).thenReturn("Player1");
      when(d_player.hasAvailableCard(CardType.DIPLOMACY)).thenReturn(true);
      Player l_targetPlayer = mock(Player.class);
      when(l_targetPlayer.getName()).thenReturn("Player2");
      when(d_gameplayStorage.getPlayers()).thenReturn(List.of(d_player, l_targetPlayer));

      d_issueOrderService.issueDiplomacy(d_player, "Player2");

      ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
      verify(d_player).issueOrder(orderCaptor.capture());
      Order capturedOrder = orderCaptor.getValue();
      assertThat(capturedOrder, instanceOf(DiplomacyOrder.class));
    }

    /** Verifies that an OrderException is thrown when the target player is not found. */
    @Test
    public void testIssueDiplomacy_TargetPlayerNotFound() {
      when(d_player.getName()).thenReturn("Player1");
      when(d_gameplayStorage.getPlayers()).thenReturn(List.of(d_player));

      assertThrows(
          OrderException.class,
          () -> d_issueOrderService.issueDiplomacy(d_player, "NonExistingPlayer"));
    }

    /**
     * Verifies that an OrderException is thrown when the target player is same as issuing player.
     */
    @Test
    public void testIssueDiplomacy_TargetSelf() {
      when(d_player.getName()).thenReturn("Player1");
      when(d_gameplayStorage.getPlayers()).thenReturn(List.of(d_player));

      assertThrows(
          OrderException.class, () -> d_issueOrderService.issueDiplomacy(d_player, "Player1"));
    }
  }

  @Nested
  class BombOrderTests {
    /** Test that issueBomb is sucessfully issued */
    @Test
    public void testIssueBomb_Succes() throws OrderException {
      Player l_enemyPlayer = mock(Player.class);
      when(d_country.getOwner()).thenReturn(l_enemyPlayer);
      when(d_player.hasAvailableCard(CardType.BOMB)).thenReturn(true);
      when(d_gameMap.getCountry("TargetCountry")).thenReturn(d_country);

      d_issueOrderService.issueBomb(d_player, "TargetCountry");
      ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
      verify(d_player).issueOrder(orderCaptor.capture());
      Order capturedOrder = orderCaptor.getValue();
      
      assertThat(capturedOrder, instanceOf(BombOrder.class));
    }

    /** Tests that issueBomb fails when the target country does not exist. */
    @Test
    void testIssueBomb_FailsWhenCountryDoesNotExist() {
      when(d_gameMap.getCountry("NonExistentCountry")).thenReturn(null);

      assertThrows(
          OrderException.class,
          () -> d_issueOrderService.issueBomb(d_player, "NonExistentCountry"));
    }

    /** Tests that issueBomb fails when the player tries to bomb themselves. */
    @Test
    void testIssueBomb_FailsWhenBombingSelf() {
      when(d_country.getOwner()).thenReturn(d_player);
      when(d_gameMap.getCountry("SelfCountry")).thenReturn(d_country);

      assertThrows(
          OrderException.class, () -> d_issueOrderService.issueBomb(d_player, "SelfCountry"));
    }

    /** Tests that issueBomb fails when the player does not have a bomb card. */
    @Test
    void testIssueBomb_FailsWhenNoBombCard() {
      Player l_enemyPlayer = mock(Player.class);
      when(d_country.getOwner()).thenReturn(l_enemyPlayer);
      when(d_player.hasAvailableCard(CardType.BOMB)).thenReturn(false);
      when(d_gameMap.getCountry("TargetCountry")).thenReturn(d_country);

      assertThrows(
          OrderException.class, () -> d_issueOrderService.issueBomb(d_player, "TargetCountry"));
    }
  } 

  /** Tests for blockade order issuance */
  @Nested
  class BlockadeOrderTests {

    /** Verifies that a blockade order is successfully issued when the target country is found. */
    @Test
    public void testIssueBlockade_Success() throws OrderException {
      when(d_player.hasAvailableCard(CardType.BLOCKADE)).thenReturn(true);
      Country l_country = mock(Country.class);
      when(l_country.getName()).thenReturn("Country1");
      when(d_player.getCountries()).thenReturn(Set.of(l_country));
      when(d_gameplayStorage.getGameMap()).thenReturn(d_gameMap);
      when(d_gameMap.getCountry("Country1")).thenReturn(l_country);

      d_issueOrderService.issueBlockade(d_player, "Country1");
      
      ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
      verify(d_player).issueOrder(orderCaptor.capture());
      Order capturedOrder = orderCaptor.getValue();

      assertThat(capturedOrder, instanceOf(BlockadeOrder.class));
    }

    /** Verifies that an OrderException is thrown when the country is not owned by the player. */
    @Test
    public void testIssueBlockade_TargetCountryNotOwned() {
      Country l_country = mock(Country.class);
      when(d_gameplayStorage.getGameMap()).thenReturn(d_gameMap);
      when(d_gameMap.getCountry("Country1")).thenReturn(l_country);

      assertThrows(
          OrderException.class, () -> d_issueOrderService.issueBlockade(d_player, "Country1"));
    }

    /** Verifies that an OrderException is thrown when the country does not exist. */
    @Test
    public void testIssueBlockade_CountryDoesNotExist() {
      assertThrows(
          OrderException.class, () -> d_issueOrderService.issueBlockade(d_player, "Country1"));
    }
  }

  @Nested
  class BombOrderTests {
    /** Test that issueBomb is sucessfully issued */
    @Test
    public void testIssueBomb_Succes() throws OrderException {
      Player l_enemyPlayer = mock(Player.class);
      when(d_country.getOwner()).thenReturn(l_enemyPlayer);
      when(d_player.hasAvailableCard(CardType.BOMB)).thenReturn(true);
      when(d_gameMap.getCountry("TargetCountry")).thenReturn(d_country);

      d_issueOrderService.issueBomb(d_player, "TargetCountry");

      ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
      verify(d_player).issueOrder(orderCaptor.capture());
      Order capturedOrder = orderCaptor.getValue();
      assertThat(capturedOrder, instanceOf(BombOrder.class));
    }

    /** Tests that issueBomb fails when the target country does not exist. */
    @Test
    void testIssueBomb_FailsWhenCountryDoesNotExist() {
      when(d_gameMap.getCountry("NonExistentCountry")).thenReturn(null);

      assertThrows(
          OrderException.class,
          () -> d_issueOrderService.issueBomb(d_player, "NonExistentCountry"));
    }

    /** Tests that issueBomb fails when the player tries to bomb themselves. */
    @Test
    void testIssueBomb_FailsWhenBombingSelf() {
      when(d_country.getOwner()).thenReturn(d_player);
      when(d_gameMap.getCountry("SelfCountry")).thenReturn(d_country);

      assertThrows(
          OrderException.class, () -> d_issueOrderService.issueBomb(d_player, "SelfCountry"));
    }

    /** Tests that issueBomb fails when the player does not have a bomb card. */
    @Test
    void testIssueBomb_FailsWhenNoBombCard() {
      Player l_enemyPlayer = mock(Player.class);
      when(d_country.getOwner()).thenReturn(l_enemyPlayer);
      when(d_player.hasAvailableCard(CardType.BOMB)).thenReturn(false);
      when(d_gameMap.getCountry("TargetCountry")).thenReturn(d_country);

      assertThrows(
          OrderException.class, () -> d_issueOrderService.issueBomb(d_player, "TargetCountry"));
    }
  }
}
