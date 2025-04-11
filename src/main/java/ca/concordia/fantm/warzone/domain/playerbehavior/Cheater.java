package ca.concordia.fantm.warzone.domain.playerbehavior;

import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.service.GameplayService;
import ca.concordia.fantm.warzone.domain.service.IssueOrderService;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** A cheating player behavior that instantly captures countries. */
public class Cheater implements PlayerBehavior {

  private final GameplayService d_gameplayService;
  private final IssueOrderService d_issueOrderService;
  private final GameplayStorage d_gameplayStorage;

  private int d_orderCount = 0;

  /**
   * Constructs a Cheater behavior with the specified issue order service and gameplay storage.
   *
   * @param p_issueOrderService the service used to issue orders
   * @param p_gameplayStorage the gameplay storage instance
   * @param d_gameplayService The gameplay service instance.
   */
  public Cheater(
      IssueOrderService p_issueOrderService,
      GameplayStorage p_gameplayStorage,
      GameplayService d_gameplayService) {
    this.d_gameplayService = d_gameplayService;
    this.d_issueOrderService = p_issueOrderService;
    this.d_gameplayStorage = p_gameplayStorage;
  }

  /**
   * Issues a cheating order that instantly captures neighboring countries.
   *
   * <p>Instantly captures neighboring countries and doubles their reinforcements in first turn.
   * Returns an empty list in second turn.
   *
   * @param p_player the player issuing the order
   * @return a list containing a cheat success message, or empty if no action taken
   * @throws IllegalStateException if the player is null or owns no countries
   */
  @Override
  public List<String> issueOrder(Player p_player) {
    List<String> l_results = new ArrayList<>();

    if (p_player.getCountries().isEmpty()) {
      throw new IllegalStateException("Player must own at least one country to cheat.");
    }

    if (d_orderCount == 0) {
      // Use the cheat method from GameplayService to capture countries
      try {
        Collection<Country> l_targetCountries = d_gameplayService.cheat(p_player);

        if (!l_targetCountries.isEmpty()) {
          StringBuilder countryNames = new StringBuilder();
          for (Country country : l_targetCountries) {
            if (countryNames.length() > 0) {
              countryNames.append(", ");
            }
            countryNames.append(country.getName());
          }
          l_results.add(
              String.format(
                  "Player '%s' cheated: instantly captured [%s]",
                  p_player.getName(), countryNames.toString()));
        }
      } catch (Exception e) {

        throw new IllegalStateException(
            "Cheater AI failed during cheat execution: " + e.getMessage(), e);
      }
      d_orderCount++;
    } else {
      // Reset counter and return empty list to signal done
      d_orderCount = 0;
    }

    return l_results;
  }
}
