package ca.concordia.fantm.warzone.domain.playerbehavior;

import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import ca.concordia.fantm.warzone.domain.service.GameplayService;
import ca.concordia.fantm.warzone.domain.service.IssueOrderService;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * A benevolent player behavior that focuses on protecting weak countries. It deploys on the weakest
 * country, never attacks, and moves armies to reinforce its weaker countries, prioritizing the
 * overall weakest.
 */
public class Benevolent implements PlayerBehavior {

  private final IssueOrderService d_issueOrderService;
  private final GameplayStorage d_gameplayStorage;
  private final GameplayService d_gameplayService;

  // State flags to track order issuance within a single turn
  private int d_actionCounter = 0; // 0: Deploy, 1: Advance, 2+: Done

  /**
   * Constructs a Benevolent behavior with the specified services.
   *
   * @param p_issueOrderService the service used to issue orders.
   * @param p_gameplayStorage the gameplay storage instance.
   * @param p_gameplayService the gameplay service instance.
   */
  public Benevolent(
      IssueOrderService p_issueOrderService,
      GameplayStorage p_gameplayStorage,
      GameplayService p_gameplayService) {
    this.d_issueOrderService = p_issueOrderService;
    this.d_gameplayStorage = p_gameplayStorage;
    this.d_gameplayService = p_gameplayService; // Store the service
  }

  /**
   * Issues orders based on the benevolent strategy.
   *
   * <p>Call 1 (Counter 0): Deploys all reinforcements to the weakest owned country.
   *
   * <p>Call 2 (Counter 1): Moves armies from the overall strongest owned country to its weakest
   * owned neighbor, if possible. Never attacks.
   *
   * <p>Call 3+ (Counter >= 2): Signals the turn is complete.
   *
   * @param p_player the player issuing the order.
   * @return a list containing deploy or advance orders, or an empty list.
   * @throws IllegalStateException if the player is null or internal errors occur.
   */
  @Override
  public List<String> issueOrder(Player p_player) {
    if (p_player == null) {
      throw new IllegalStateException("Player cannot be null.");
    }
    List<Country> l_ownedCountries = new ArrayList<>(p_player.getCountries());

    // If the player owns no countries, they cannot issue orders.
    if (l_ownedCountries.isEmpty()) {
      return new ArrayList<>(); // Return empty list immediately
    }

    List<String> l_results = new ArrayList<>();

    // --- Action based on counter ---
    switch (d_actionCounter) {
      case 0: // Deploy Phase
        if (l_ownedCountries.isEmpty()) {
          // No reinforcements to deploy this turn.
        } else {
          // --- Deploy Logic ---
          Country l_weakestDeployTarget = findWeakestCountry(l_ownedCountries);
          int l_availableReinforcements = p_player.getAvailableReinforcements();

          if (l_availableReinforcements > 0) {
            try {
              d_issueOrderService.issueDeploy(
                  p_player, l_weakestDeployTarget.getName(), l_availableReinforcements);
              l_results.add(
                  String.format(
                      "Benevolent player '%s' deployed %d reinforcements to weakest country [%s]",
                      p_player.getName(),
                      l_availableReinforcements,
                      l_weakestDeployTarget.getName()));
            } catch (OrderException l_e) {
              throw new IllegalStateException(
                  "Benevolent AI failed during deploy phase: " + l_e.getMessage(), l_e);
            }
          }
        }
        // Transition to the next phase for the next call
        d_actionCounter = 1;
        return l_results;

      case 1: // Advance Phase
        // Check if any owned country has armies available to advance (more than 1)
        boolean l_canSourceAnyAdvance =
            l_ownedCountries.stream().anyMatch(c -> c.getNumArmies() > 1);

        if (!l_canSourceAnyAdvance) {
          // No possible advance source, end turn and reset for next round
          d_actionCounter = 0;
          return new ArrayList<>();
        }

        List<Country> l_potentialSources = findStrongestCountries(l_ownedCountries);

        // Iterate through potential sources until a valid advance is found
        boolean l_advanceIssued = false;
        for (Country l_sourceCountry : l_potentialSources) {
          if (l_sourceCountry.getNumArmies() <= 1) {
            continue; // This source cannot advance
          }

          Optional<Country> l_targetNeighbor =
              findWeakestOwnedNeighbor(l_ownedCountries, l_sourceCountry);

          if (l_targetNeighbor.isPresent()) {
            Country l_destinationCountry = l_targetNeighbor.get();
            int l_armiesToMove = l_sourceCountry.getNumArmies() - 1;

            if (l_armiesToMove > 0) {
              try {
                d_issueOrderService.issueAdvance(
                    p_player,
                    l_sourceCountry.getName(),
                    l_destinationCountry.getName(),
                    l_armiesToMove);
                l_results.add(
                    String.format(
                        "Benevolent player '%s' reinforced [%s] with %d armies from [%s]",
                        p_player.getName(),
                        l_destinationCountry.getName(),
                        l_armiesToMove,
                        l_sourceCountry.getName()));
                l_advanceIssued = true;
                break; // Found a valid advance, stop searching
              } catch (OrderException l_e) {
                throw new IllegalStateException(
                    "Benevolent AI failed during advance phase: " + l_e.getMessage(), l_e);
              }
            }
          } // else: This strongest country has no suitable owned neighbor.

          if (l_advanceIssued) {
            break; // Exit outer loop if advance was issued
          }
        }

        // If loop completes without issuing an advance
        if (!l_advanceIssued) {
          d_actionCounter = 0; // Reset for next round
          return new ArrayList<>(); // Signal DONE
        }

        // Transition to the next phase (Done) after issuing an advance
        d_actionCounter = 2;
        return l_results;

      default: // Done Phase (counter >= 2)
        d_actionCounter = 0; // Reset for next round
        return new ArrayList<>();
    }
  }

  /**
   * Finds the player's country with the fewest armies.
   *
   * @param p_ownedCountries A list of countries owned by the player.
   * @return The {@link Country} with the minimum number of armies.
   * @throws IllegalStateException if the input list is empty.
   */
  private Country findWeakestCountry(List<Country> p_ownedCountries) {
    if (p_ownedCountries.isEmpty()) {
      throw new IllegalStateException("Player has no countries to find the weakest among.");
    }
    return p_ownedCountries.stream()
        .min(Comparator.comparingInt(Country::getNumArmies))
        .orElseThrow(
            () -> new IllegalStateException("Cannot find weakest country among owned countries."));
  }

  /**
   * Finds the neighbor of a given country that is also owned by the player and has the fewest
   * armies.
   *
   * @param p_ownedCountries A list of all countries owned by the player.
   * @param p_country The country whose neighbors are to be checked.
   * @return An {@link Optional} containing the weakest owned neighbor {@link Country}, or an empty
   *     Optional if no owned neighbors are found.
   */
  private Optional<Country> findWeakestOwnedNeighbor(
      List<Country> p_ownedCountries, Country p_country) {
    return p_country.getNeighbors().stream()
        .filter(p_ownedCountries::contains)
        .min(Comparator.comparingInt(Country::getNumArmies));
  }

  /**
   * Finds all countries owned by the player that are tied for the maximum number of armies.
   *
   * @param p_ownedCountries A list of countries owned by the player.
   * @return A {@link List} of {@link Country} objects that have the highest number of armies among
   *     the player's owned countries.
   * @throws IllegalStateException if the input list is empty.
   */
  private List<Country> findStrongestCountries(List<Country> p_ownedCountries) {
    if (p_ownedCountries.isEmpty()) {
      throw new IllegalStateException("Player has no countries to find the strongest among.");
    }
    int l_maxArmies = p_ownedCountries.stream().mapToInt(Country::getNumArmies).max().orElse(0);

    return p_ownedCountries.stream()
        .filter(country -> country.getNumArmies() == l_maxArmies)
        .toList();
  }
}
