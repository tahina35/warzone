package ca.concordia.fantm.warzone.infrastructure;

import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Renders a GameMap to a console string representation for different phases. */
public class ConsoleMapRenderer {

  /** Constructs an instance of {@link ConsoleMapRenderer} */
  public ConsoleMapRenderer() {}

  /**
   * Renders the pre-game map without showing players and armies.
   *
   * @param p_map the GameMap to render
   * @return the string representation of the pre-game map
   */
  public String renderPreGameMap(GameMap p_map) {
    StringBuilder l_builder = new StringBuilder();
    Set<Pair> l_crossEdge = new HashSet<>();
    List<Continent> l_sortedContinents = new ArrayList<>(p_map.getContinents());
    l_sortedContinents.sort(Comparator.comparing(Continent::getContinentName));
    for (Continent l_continent : l_sortedContinents) { // go through all continent
      Set<Pair> l_contEdge = new HashSet<>();
      Set<Country> l_singleCont = new HashSet<>();
      l_builder.append("<").append(l_continent.getContinentName()).append(">:\n");
      for (Country l_country :
          l_continent.getCountries()) { // go through all country part of continent
        if (l_country.getNeighbors().isEmpty()) {
          l_singleCont.add(l_country);
        } else {
          for (Country l_neighbor :
              l_country.getNeighbors()) { // for all neighbors, create a pair of country
            Pair l_currentEdge = new Pair(l_country, l_neighbor);
            if (!l_country
                .getContinent()
                .equals(
                    l_neighbor
                        .getContinent())) { // if continent is different, add it to set of cross
              // continent edge
              l_crossEdge.add(l_currentEdge);
            } else {
              l_contEdge.add(l_currentEdge); // else add it to set of continental edge
            }
          }
        }
      }
      List<Pair> l_sortedContEdge = new ArrayList<>(l_contEdge);
      l_sortedContEdge.sort(Comparator.comparing(Pair::toString));
      for (Pair l_pair : l_sortedContEdge) {
        l_builder.append(
            l_pair.toString()); // after sorting lexicographically the edges append it to the string
      }
      List<Country> l_sortedSingleCont = new ArrayList<>(l_singleCont);
      l_sortedSingleCont.sort(Comparator.comparing(Country::getName));
      for (Country l_cont : l_sortedSingleCont) {
        l_builder.append("[").append(l_cont.getName()).append("]").append("\n");
      }
      l_builder.append("\n");
    }
    if (!l_crossEdge.isEmpty()) { // if cross continent edge not empty append it to the string
      List<Pair> l_sortedCrossEdge = new ArrayList<>(l_crossEdge);
      l_sortedCrossEdge.sort(Comparator.comparing(Pair::toString));
      l_builder.append("Cross-Continent:\n");
      for (Pair l_pair : l_sortedCrossEdge) {
        l_builder
            .append("[")
            .append(l_pair.d_x.getName())
            .append("] <")
            .append(l_pair.d_x.getContinent().getName())
            .append("> -- [")
            .append(l_pair.d_y.getName())
            .append("] <")
            .append(l_pair.d_y.getContinent().getName())
            .append(">\n");
      }
    }

    if (!l_builder.isEmpty() && l_builder.charAt(l_builder.length() - 1) == '\n') {
      l_builder.setLength(l_builder.length() - 1);
    }

    return l_builder.toString();
  }

  /**
   * Renders the in-game map showing country owners and armies.
   *
   * @param p_map the GameMap to render
   * @return the string representation of the in-game map
   */
  public String renderInGameMap(GameMap p_map) {
    StringBuilder l_builder = new StringBuilder();
    Set<Pair> l_crossEdge = new HashSet<>();
    List<Continent> l_sortedContinents = new ArrayList<>(p_map.getContinents());
    l_sortedContinents.sort(Comparator.comparing(Continent::getContinentName));
    for (Continent l_continent : l_sortedContinents) { // go through all continent
      Set<Pair> l_contEdge = new HashSet<>();
      l_builder.append("<").append(l_continent.getContinentName()).append(">:\n");
      for (Country l_country :
          l_continent.getCountries()) { // go through all country part of continent
        for (Country l_neighbor :
            l_country.getNeighbors()) { // for all neighbors, create a pair of country
          Pair l_currentEdge = new Pair(l_country, l_neighbor);
          if (!l_country
              .getContinent()
              .equals(
                  l_neighbor.getContinent())) { // if continent is different, add it to set of cross
            // continent edge
            l_crossEdge.add(l_currentEdge);
          } else {
            l_contEdge.add(l_currentEdge); // else add it to set of continental edge
          }
        }
      }
      List<Pair> l_sortedContEdge = new ArrayList<>(l_contEdge);
      l_sortedContEdge.sort(Comparator.comparing(Pair::toString));
      for (Pair l_pair : l_sortedContEdge) {
        l_builder.append(
            l_pair.getEdge()); // after sorting lexicographically the edges append it to the string
      }
      l_builder.append("\n");
    }
    if (!l_crossEdge.isEmpty()) { // if cross continent edge not empty append it to the string
      List<Pair> l_sortedCrossEdge = new ArrayList<>(l_crossEdge);
      l_sortedCrossEdge.sort(Comparator.comparing(Pair::toString));
      l_builder.append("Cross-Continent:\n");
      for (Pair l_pair : l_sortedCrossEdge) {
        String l_xOwner =
            l_pair.getx().getOwner() == null ? "None" : l_pair.getx().getOwner().getName();
        String l_yOwner =
            l_pair.gety().getOwner() == null ? "None" : l_pair.gety().getOwner().getName();
        l_builder
            .append("[")
            .append(l_pair.getx().getName())
            .append("] <")
            .append(l_pair.getx().getContinent().getName())
            .append("> (")
            .append(l_xOwner)
            .append(", ")
            .append(l_pair.getx().getNumArmies())
            .append(") -- [")
            .append(l_pair.gety().getName())
            .append("] <")
            .append(l_pair.gety().getContinent().getName())
            .append("> (")
            .append(l_yOwner)
            .append(", ")
            .append(l_pair.gety().getNumArmies())
            .append(")\n");
      }
    }

    // Remove the trailing newline if present.
    if (!l_builder.isEmpty() && l_builder.charAt(l_builder.length() - 1) == '\n') {
      l_builder.setLength(l_builder.length() - 1);
    }

    return l_builder.toString();
  }

  /** class pair representing a pair of country (x,y) */
  private static class Pair {
    private final Country d_x;
    private final Country d_y;

    /**
     * custom constructor, ensure that the country with the 'smaller' name is first
     *
     * @param p_x country
     * @param p_y country
     */
    public Pair(Country p_x, Country p_y) {
      if (p_x.getName().compareTo(p_y.getName()) < 0) {
        this.d_x = p_x;
        this.d_y = p_y;
      } else {
        this.d_x = p_y;
        this.d_y = p_x;
      }
    }

    /**
     * Indicate if another pair is equal to this pair
     *
     * @return true if both country are the same
     */
    @Override
    public boolean equals(Object p_other) {
      if (p_other == this) {
        return true;
      }
      if (!(p_other instanceof Pair l_other)) {
        return false;
      }
      return this.d_x.equals(l_other.d_x) && this.d_y.equals(l_other.d_y);
    }

    /**
     * Override of hashcode
     *
     * @return return hashcode of pair object
     */
    @Override
    public int hashCode() {
      return Objects.hash(d_x.hashCode() * d_y.hashCode());
    }

    /**
     * String representation of a pair of country
     *
     * @return String
     */
    public String toString() {
      return "[" + d_x.getName() + "]" + " -- [" + d_y.getName() + "]\n";
    }

    /**
     * String representation of a edge of country
     *
     * @return string
     */
    public String getEdge() {
      String l_xOwner = d_x.getOwner() == null ? "None" : d_x.getOwner().getName();
      String l_yOwner = d_y.getOwner() == null ? "None" : d_y.getOwner().getName();
      return "["
          + d_x.getName()
          + "] ("
          + l_xOwner
          + ", "
          + d_x.getNumArmies()
          + ") -- ["
          + d_y.getName()
          + "] ("
          + l_yOwner
          + ", "
          + d_y.getNumArmies()
          + ")\n";
    }

    /**
     * return first country in pair
     *
     * @return first country
     */
    public Country getx() {
      return this.d_x;
    }

    /**
     * return second country in pair
     *
     * @return second country
     */
    public Country gety() {
      return this.d_y;
    }
  }
}
