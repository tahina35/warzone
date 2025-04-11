package ca.concordia.fantm.warzone.domain.playerbehavior;

import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.enums.CardType;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import ca.concordia.fantm.warzone.domain.service.GameplayService;
import ca.concordia.fantm.warzone.domain.service.IssueOrderService;
import java.io.Serializable;
import java.util.*;
import java.util.AbstractMap.SimpleEntry;

/** Represents the implementation of an aggressive player behavior in a aggressive strategy. */
public class AggressivePlayerBehavior implements PlayerBehavior, Serializable {

  /** The service used to issue orders. */
  private final IssueOrderService d_issueOrderService;

  /** A flag to indicate if the player has attacked in the current round. */
  private boolean d_hasAttacked = false;

  /**
   * An iterator to iterate over the list of countries to be moved. This is used to keep track of
   * the countries that need moved in the next rounds.
   */
  private Iterator<Country[]> d_countryMovementIterator;

  /**
   * Constructs an AggressivePlayerBehavior with the specified issue order service
   *
   * @param p_issueOrderService the service used to issue orders
   * @param p_gameplayStorage the gameplay storage instance
   * @param p_gameplayService the gameplay service instance
   */
  public AggressivePlayerBehavior(
      IssueOrderService p_issueOrderService,
      GameplayStorage p_gameplayStorage,
      GameplayService p_gameplayService) {
    this.d_issueOrderService = p_issueOrderService;
  }

  /**
   * Issues a deploy or advance or airlift order for the specified player using the 'aggressive'
   * strategy.
   *
   * @param p_player the player issuing the order
   * @return a list containing an order message if an order was issued, or an empty list if no order
   *     is issued
   */
  @Override
  public List<String> issueOrder(Player p_player) {
    List<String> l_results = new ArrayList<>();

    int l_availableReinforcements = p_player.getAvailableReinforcements();
    Country l_strongestCountry = findStrongestCountryOwned(p_player.getCountries());
    if (l_strongestCountry == null) {
      return l_results;
    }

    if (l_availableReinforcements != 0) {
      d_hasAttacked = false;
      d_countryMovementIterator = moveArmies(l_strongestCountry, p_player).iterator();
      // deploy armies to the strongest country
      try {
        d_issueOrderService.issueDeploy(
            p_player, l_strongestCountry.getName(), l_availableReinforcements);
        l_results.add(
            String.format(
                "Player '%s' issued a deploy order: %d reinforcements to [%s]",
                p_player.getName(), l_availableReinforcements, l_strongestCountry.getName()));
      } catch (OrderException e) {
        throw new RuntimeException(e);
      }

    } else {

      if (d_hasAttacked) {
        // move armies to maximize aggregation of forces in one country
        if (findWeakestNeighboringEnemyCountry(l_strongestCountry) != null) {
          if (d_countryMovementIterator.hasNext()) {
            Country[] l_countries = d_countryMovementIterator.next();
            Country l_sourceCountry = l_countries[0];
            Country l_destinationCountry = l_countries[1];

            if(p_player.getCountries().contains(l_sourceCountry)) {
              if (p_player.hasAvailableCard(CardType.AIRLIFT)
                      && !l_destinationCountry.equals(
                      l_strongestCountry)) { // Check if player has Airlift card and the country is
                // not adjacent to the strongest country
                try {
                  d_issueOrderService.issueAirlift(
                          p_player,
                          l_sourceCountry.getName(),
                          l_strongestCountry.getName(),
                          l_sourceCountry.getNumArmies());
                  l_results.add(
                          String.format(
                                  "Player '%s' issued an airlift order from [%s] to [%s] with %d armies.",
                                  p_player.getName(),
                                  l_sourceCountry.getName(),
                                  l_strongestCountry.getName(),
                                  l_sourceCountry.getNumArmies()));
                } catch (OrderException e) {
                  throw new RuntimeException(e);
                }

              } else {
                try {
                  d_issueOrderService.issueAdvance(
                          p_player,
                          l_sourceCountry.getName(),
                          l_destinationCountry.getName(),
                          l_sourceCountry.getNumArmies());
                  l_results.add(
                          String.format(
                                  "Player '%s' issued an advance order from [%s] to [%s] with %d armies.",
                                  p_player.getName(),
                                  l_sourceCountry.getName(),
                                  l_destinationCountry.getName(),
                                  l_sourceCountry.getNumArmies()));
                } catch (OrderException e) {
                  throw new RuntimeException(e);
                }
              }
            }
          }
        }

      } else {
        // advance armies to the weakest neighboring enemy country
        Country l_destinationCountry = findWeakestNeighboringEnemyCountry(l_strongestCountry);

        if (l_strongestCountry.getNumArmies() == 0) {
          return new ArrayList<>();
        }

        if (l_destinationCountry != null) { // The strongest country has neighboring enemy countries
          try {
            d_issueOrderService.issueAdvance(
                p_player,
                l_strongestCountry.getName(),
                l_destinationCountry.getName(),
                l_strongestCountry.getNumArmies());
            l_results.add(
                String.format(
                    "Player '%s' issued an advance order from [%s] to [%s] with %d armies.",
                    p_player.getName(),
                    l_strongestCountry.getName(),
                    l_destinationCountry.getName(),
                    l_strongestCountry.getNumArmies()));
          } catch (OrderException e) {
            throw new RuntimeException(e);
          }

        } else {
          // move armies from the strongest country closer to enemy country
          String l_res = advanceArmiesCloserToEnemyCountry(l_strongestCountry, p_player);
          l_results.add(l_res);
        }

        d_hasAttacked = true;
      }
    }

    return l_results;
  }

  /**
   * Finds the strongest country a player owns
   *
   * @return the strongest {@link Country} a player owns
   */
  private Country findStrongestCountryOwned(Set<Country> p_playerCountries) {
    int l_maxArmies = 0;
    Country l_strongestCountry = p_playerCountries.stream().findFirst().orElse(null);

    for (Country l_country : p_playerCountries) {
      if (l_country.getNumArmies() > l_maxArmies) {
        l_maxArmies = l_country.getNumArmies();
        l_strongestCountry = l_country;
      }
    }

    return l_strongestCountry;
  }

  /**
   * Finds the weakest neighboring enemy country of a country.
   *
   * @param p_sourceCountry The source country.
   * @return The weakest neighboring enemy country
   */
  private Country findWeakestNeighboringEnemyCountry(Country p_sourceCountry) {
    int l_minArmies = p_sourceCountry.getNumArmies();
    Country l_weakestCountry = null;

    for (Country l_country : p_sourceCountry.getNeighbors()) {
      if (!l_country.getOwner().equals(p_sourceCountry.getOwner())
          && l_country.getNumArmies() < l_minArmies) {
        l_minArmies = l_country.getNumArmies();
        l_weakestCountry = l_country;
      }
    }

    return l_weakestCountry;
  }

  /**
   * Finds the distance from a country the player own to the closest enemy country using BFS.
   *
   * @param p_sourceCountry The source country
   * @param p_player The player who owns the source country
   * @return The distance to the closest enemy country, or Integer.MAX_VALUE if no enemy is
   *     reachable
   */
  private SimpleEntry<Country, Integer> findDistanceToClosestEnemyCountry(
      Country p_sourceCountry, Player p_player) {

    Queue<Country> l_queue = new LinkedList<>();
    Map<Country, Integer> l_distanceMap = new HashMap<>();
    Set<Country> l_visited = new HashSet<>();

    l_queue.add(p_sourceCountry);
    l_visited.add(p_sourceCountry);
    l_distanceMap.put(p_sourceCountry, 0);

    while (!l_queue.isEmpty()) {
      Country l_current = l_queue.poll();
      int l_currentDistance = l_distanceMap.get(l_current);

      // Check if this is an enemy country
      if (l_current.getOwner() != null && l_current.getOwner() != p_player) {
        return new SimpleEntry<>(l_current, l_currentDistance);
      }

      // Check all neighbors
      for (Country l_neighbor : l_current.getNeighbors()) {
        if (!l_visited.contains(l_neighbor)) {
          l_visited.add(l_neighbor);
          l_distanceMap.put(l_neighbor, l_currentDistance + 1);
          l_queue.add(l_neighbor);
        }
      }
    }

    return new SimpleEntry<>(null, Integer.MAX_VALUE); // No enemy country reachable
  }

  /**
   * Advances armies from the strongest country to the country neighbor which is closest to an enemy
   * country. If the player has an Airlift card, it will use the Airlift card to attack the closest
   * enemy country.
   *
   * @param p_strongestCountry The strongest country the player own
   * @param p_player the player issuing the order
   * @return a list of string representing the issued orders
   */
  private String advanceArmiesCloserToEnemyCountry(Country p_strongestCountry, Player p_player) {

    Country l_destinationCountry = null;
    Country l_closestEnemyCountry = null;
    String l_result = "";
    int l_shortestDistance = Integer.MAX_VALUE;

    for (Country l_neighbor : p_strongestCountry.getNeighbors()) {
      SimpleEntry<Country, Integer> l_closestEnemyCountryEntry =
          findDistanceToClosestEnemyCountry(l_neighbor, p_player);
      if (l_closestEnemyCountryEntry.getValue() < l_shortestDistance) {
        l_shortestDistance = l_closestEnemyCountryEntry.getValue();
        l_destinationCountry = l_neighbor;
        l_closestEnemyCountry = l_closestEnemyCountryEntry.getKey();
      }
    }

    if (l_destinationCountry != null) {
      try {
        if (p_player.hasAvailableCard(
            CardType
                .AIRLIFT)) { // if player has airlift card, directly attack closest enemy country
          d_issueOrderService.issueAirlift(
              p_player,
              p_strongestCountry.getName(),
              l_closestEnemyCountry.getName(),
              p_strongestCountry.getNumArmies());
          l_result =
              String.format(
                  "Player '%s' issued an airlift order from [%s] to [%s] with %d armies.",
                  p_player.getName(),
                  p_strongestCountry.getName(),
                  l_closestEnemyCountry.getName(),
                  p_strongestCountry.getNumArmies());
        } else { // move armies to the closest enemy country
          d_issueOrderService.issueAdvance(
              p_player,
              p_strongestCountry.getName(),
              l_destinationCountry.getName(),
              p_strongestCountry.getNumArmies());
          l_result =
              String.format(
                  "Player '%s' issued an advance order from [%s] to [%s] with %d armies.",
                  p_player.getName(),
                  p_strongestCountry.getName(),
                  l_destinationCountry.getName(),
                  p_strongestCountry.getNumArmies());
        }
      } catch (OrderException e) {
        throw new RuntimeException(e);
      }

    } else {
      throw new IllegalStateException("Game must have at least one enemy country.");
    }

    return l_result;
  }

  /**
   * Moves armies to maximize aggregation of forces in one country
   *
   * @param p_strongestCountry The strongest country a player owns
   * @param p_player The player who owns the strongest country
   */
  private List<Country[]> moveArmies(Country p_strongestCountry, Player p_player) {
    List<Country[]> l_results = new ArrayList<>();
    Queue<Country> l_queue = new LinkedList<>();
    Set<Country> l_visited = new HashSet<>();

    l_queue.add(p_strongestCountry);
    l_visited.add(p_strongestCountry);

    while (!l_queue.isEmpty()) {
      Country l_current = l_queue.poll();

      // Check all neighbors
      for (Country l_neighbor : l_current.getNeighbors()) {
        if (l_neighbor.getOwner().equals(p_player) && !l_visited.contains(l_neighbor)) {
          if (l_neighbor.getNumArmies() != 0) {
            l_results.add(new Country[] {l_neighbor, l_current});
          }
          l_visited.add(l_neighbor);
          l_queue.add(l_neighbor);
        }
      }
    }

    return l_results;
  }
}
