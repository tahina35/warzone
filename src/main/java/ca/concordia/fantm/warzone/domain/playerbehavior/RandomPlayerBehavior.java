package ca.concordia.fantm.warzone.domain.playerbehavior;

import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import ca.concordia.fantm.warzone.domain.service.GameplayService;
import ca.concordia.fantm.warzone.domain.service.IssueOrderService;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Random behavior for Player */
public class RandomPlayerBehavior implements PlayerBehavior, Serializable {
  /** The {@link IssueOrderService} instance */
  private final IssueOrderService d_issueOrderService;

  /** Number of attacks */
  private int d_numbOfAttack;

  /** Number of moves */
  private int d_numbOfMove;

  /**
   * Construct a RandomPayerBehavior using specified IssueOrderService and GameplayStorage
   *
   * @param p_issueOrderService the service use to issue order
   * @param p_gameplayStorage the gameplay storage in use
   * @param p_gameplayService the gameplay service
   */
  public RandomPlayerBehavior(
      IssueOrderService p_issueOrderService,
      GameplayStorage p_gameplayStorage,
      GameplayService p_gameplayService) {
    this.d_issueOrderService = p_issueOrderService;
    d_numbOfAttack = 0;
    d_numbOfMove = 0;
  }

  /**
   * Issue order using the 'random' behavior
   *
   * @param p_player player issuing the order
   * @return a list containing an order message if an order was issued, or a empty list if none are
   *     issued
   */
  @Override
  public List<String> issueOrder(Player p_player) {
    List<String> l_results = new ArrayList<>();
    int l_availableReinforcements = p_player.getAvailableReinforcements();
    Set<Country> l_countries = p_player.getCountries();
    if (l_countries == null || l_countries.size() == 0) {
      return l_results;
    }
    List<Country> l_possibleAttackingCountry =
        new ArrayList<>(); // get all player owned country with army
    for (Country l_country : l_countries) {
      if (l_country.getNumArmies() > 0) {
        l_possibleAttackingCountry.add(l_country);
      }
    }
    Collections.shuffle(l_possibleAttackingCountry, new Random()); // shuffle it
    if (l_availableReinforcements != 0) { // if available reinforcement deploy all to random country
      int index = new Random().nextInt(l_countries.size());
      Iterator<Country> l_iterOwnCountry = l_countries.iterator();
      for (int i = 0; i < index; i++) {
        l_iterOwnCountry.next();
      }
      Country l_randomCountryDeploy = l_iterOwnCountry.next();
      try {
        d_issueOrderService.issueDeploy(
            p_player, l_randomCountryDeploy.getName(), l_availableReinforcements);
        l_results.add(
            String.format(
                "Player '%s' issued a deploy order: %d reinforcements to [%s]",
                p_player.getName(), l_availableReinforcements, l_randomCountryDeploy.getName()));

        Random l_rand = new Random();
        if (l_possibleAttackingCountry.size() != 0) {
          if (l_possibleAttackingCountry.size() == 1) {
            d_numbOfAttack = l_rand.nextInt(l_possibleAttackingCountry.size() + 1);
            d_numbOfMove = l_rand.nextInt(l_possibleAttackingCountry.size() + 1);
          }
          d_numbOfAttack = l_rand.nextInt(l_possibleAttackingCountry.size());
          d_numbOfMove = l_rand.nextInt(l_possibleAttackingCountry.size());
        }

      } catch (OrderException e) {
        throw new RuntimeException(e);
      }
      ;
    } else {
      if (d_numbOfAttack != 0) {
        if (l_possibleAttackingCountry.size() > 0) {
          Set<Country> l_possibleTarget = new HashSet<>();
          Country l_attackCountry = l_possibleAttackingCountry.get(0);
          for (Country l_neighbor : l_attackCountry.getNeighbors()) {
            if (l_neighbor.getOwner() != p_player) {
              l_possibleTarget.add(l_neighbor);
            }
          }
          if (l_possibleTarget.size() != 0) {
            int l_randTarget = new Random().nextInt(l_possibleTarget.size());
            Iterator<Country> l_iterTarget = l_possibleTarget.iterator();
            for (int i = 0; i < l_randTarget; i++) {
              l_iterTarget.next();
            }
            Country l_target = l_iterTarget.next();
            int l_units = new Random().nextInt(l_attackCountry.getNumArmies()) + 1;
            try {
              d_issueOrderService.issueAdvance(
                  p_player, l_attackCountry.getName(), l_target.getName(), l_units);

              l_results.add(
                  String.format(
                      "Player '%s' issued an advance order from [%s] to [%s] with %d armies.",
                      p_player.getName(), l_attackCountry.getName(), l_target.getName(), l_units));
            } catch (OrderException e) {
              throw new RuntimeException(e);
            }
          }
        }
        d_numbOfAttack--;
      } else {
        if (d_numbOfMove != 0) {
          Random l_rand = new Random();
          Set<Country> l_possibleFromCountry = new HashSet<>();
          for (Country l_country : l_countries) {
            if (l_country.getNumArmies() > 0) {
              l_possibleFromCountry.add(l_country);
            }
          }
          if (l_possibleFromCountry.size() > 0) {
            int l_fromCountryIndex = l_rand.nextInt(l_possibleFromCountry.size());
            Iterator<Country> l_iterFrom = l_possibleFromCountry.iterator();
            Country l_fromCountry = null;
            Country l_toCountry = null;
            for (int i = 0; i < l_fromCountryIndex; i++) {
              l_iterFrom.next();
            }
            l_fromCountry = l_iterFrom.next();
            Set<Country> l_possibleToCountry = new HashSet<>();
            for (Country l_neighbor : l_fromCountry.getNeighbors()) {
              if (l_neighbor.getOwner() == p_player) {
                l_possibleToCountry.add(l_neighbor);
              }
            }
            if (l_possibleToCountry.size() != 0) {
              int l_toCountryIndex = l_rand.nextInt(l_possibleToCountry.size());
              Iterator<Country> l_iterTo = l_possibleToCountry.iterator();
              for (int i = 0; i < l_toCountryIndex; i++) {
                l_iterTo.next();
              }
              l_toCountry = l_iterTo.next();
            }
            if (l_toCountry != null) {
              try {
                int l_armyMove = l_rand.nextInt(l_fromCountry.getNumArmies()) + 1;
                d_issueOrderService.issueAdvance(
                    p_player, l_fromCountry.getName(), l_toCountry.getName(), l_armyMove);
                l_results.add(
                    String.format(
                        "Player '%s' issued an advance order from [%s] to [%s] with %d armies.",
                        p_player.getName(),
                        l_fromCountry.getName(),
                        l_toCountry.getName(),
                        l_armyMove));
              } catch (OrderException e) {
                throw new RuntimeException(e);
              }
            }
          }
        }
        d_numbOfMove--;
      }
    }

    return l_results;
  }
}
