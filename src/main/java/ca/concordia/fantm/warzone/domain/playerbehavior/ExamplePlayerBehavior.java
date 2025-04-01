package ca.concordia.fantm.warzone.domain.playerbehavior;

import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import ca.concordia.fantm.warzone.domain.service.IssueOrderService;
import java.util.ArrayList;
import java.util.List;

/** A sample implementation of the PlayerBehavior interface. */
public class ExamplePlayerBehavior implements PlayerBehavior {

  private final IssueOrderService d_issueOrderService;
  private final GameplayStorage d_gameplayStorage;

  /**
   * Constructs an ExamplePlayerBehavior with the specified issue order service and gameplay
   * storage.
   *
   * @param p_issueOrderService the service used to issue orders
   * @param p_gameplayStorage the gameplay storage instance
   */
  public ExamplePlayerBehavior(
      IssueOrderService p_issueOrderService, GameplayStorage p_gameplayStorage) {
    this.d_issueOrderService = p_issueOrderService;
    this.d_gameplayStorage = p_gameplayStorage;
  }

  /**
   * Issues a deploy order for the specified player.
   *
   * <p>If the player has no available reinforcements, an empty list is returned, indicating no
   * further orders this round. If the player owns no country, an IllegalStateException is thrown.
   * Otherwise, a deploy order is issued for the player's first available country.
   *
   * @param p_player the player issuing the order
   * @return a list containing an order message if an order was issued, or an empty list if no order
   *     is issued
   * @throws IllegalStateException if the player owns no country
   * @throws RuntimeException if an OrderException occurs during order issuance
   */
  @Override
  public List<String> issueOrder(Player p_player) {
    List<String> l_results = new ArrayList<>();
    int l_availableReinforcements = p_player.getAvailableReinforcements();
    if (l_availableReinforcements == 0) {
      return l_results; // Empty list indicates player is done issuing orders this round
    }
    Country l_country = p_player.getCountries().stream().findFirst().orElse(null);
    if (l_country == null) {
      throw new IllegalStateException("Player must own at least one country.");
    }
    try {
      d_issueOrderService.issueDeploy(p_player, l_country.getName(), 1);
      l_results.add(
          String.format(
              "Player '%s' issued a deploy order: %d reinforcements to [%s]",
              p_player.getName(), 1, l_country.getName()));
    } catch (OrderException e) {
      throw new RuntimeException(e);
    }
    return l_results;
  }
}
