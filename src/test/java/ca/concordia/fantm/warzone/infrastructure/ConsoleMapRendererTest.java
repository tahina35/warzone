package ca.concordia.fantm.warzone.infrastructure;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests for {@link ConsoleMapRenderer} methods. */
class ConsoleMapRendererTest {

  /** The GameMap instance used for testing. */
  private GameMap d_map;

  /** The ConsoleMapRenderer instance used to render maps. */
  private ConsoleMapRenderer d_mapRenderer;

  /** Initializes a new GameMap and ConsoleMapRenderer before each test. */
  @BeforeEach
  void setup() {
    d_map = new GameMap();
    d_mapRenderer = new ConsoleMapRenderer();
  }

  /** Tests the pre-game map rendering. */
  @Test
  void testRenderPreGameMap() {
    d_map = createGameMap();

    String expected =
        """
                <Europe>:
                [France] -- [Germany]
                [France] -- [Spain]
                [France] -- [United_Kingdom]
                [Iceland] -- [United_Kingdom]
                [Portugal] -- [Spain]

                <North_America>:
                [Canada] -- [Greenland]
                [Canada] -- [United_States_of_America]
                [Mexico] -- [United_States_of_America]

                Cross-Continent:
                [Greenland] <North_America> -- [Iceland] <Europe>""";

    assertThat(d_mapRenderer.renderPreGameMap(d_map), is(expected));
  }

  /** Tests the in-game map rendering. */
  @Test
  void testRenderInGameMap() {
    d_map = createGameMap();

    String expected =
        """
              <Europe>:
              [France] (Player2, 4) -- [Germany] (Player2, 5)
              [France] (Player2, 4) -- [Spain] (Player2, 0)
              [France] (Player2, 4) -- [United_Kingdom] (Player2, 4)
              [Iceland] (Player2, 0) -- [United_Kingdom] (Player2, 4)
              [Portugal] (Player2, 0) -- [Spain] (Player2, 0)

              <North_America>:
              [Canada] (Player1, 2) -- [Greenland] (Player1, 0)
              [Canada] (Player1, 2) -- [United_States_of_America] (Player1, 10)
              [Mexico] (Player1, 0) -- [United_States_of_America] (Player1, 10)

              Cross-Continent:
              [Greenland] <North_America> (Player1, 0) -- [Iceland] <Europe> (Player2, 0)""";

    assertThat(d_mapRenderer.renderInGameMap(d_map), is(expected));
  }

  /**
   * Creates a sample GameMap with predefined continents, countries, and players.
   *
   * @return a populated GameMap instance
   */
  private static GameMap createGameMap() {
    Continent l_northAmerica = new Continent("North_America", 5);

    Country l_greenland = new Country("Greenland");
    Country l_canada = new Country("Canada");
    Country l_usa = new Country("United_States_of_America");
    Country l_mexico = new Country("Mexico");

    l_greenland.addNeighbor(l_canada);
    l_canada.addNeighbor(l_usa);
    l_usa.addNeighbor(l_mexico);

    l_northAmerica.addCountry(l_greenland);
    l_northAmerica.addCountry(l_canada);
    l_northAmerica.addCountry(l_usa);
    l_northAmerica.addCountry(l_mexico);

    Continent l_europe = new Continent("Europe", 6);

    Country l_france = new Country("France");
    Country l_spain = new Country("Spain");
    Country l_germany = new Country("Germany");
    Country l_portugal = new Country("Portugal");
    Country l_uk = new Country("United_Kingdom");
    Country l_iceland = new Country("Iceland");

    l_portugal.addNeighbor(l_spain);
    l_spain.addNeighbor(l_france);
    l_france.addNeighbor(l_germany);
    l_france.addNeighbor(l_uk);
    l_uk.addNeighbor(l_iceland);

    l_europe.addCountry(l_portugal);
    l_europe.addCountry(l_spain);
    l_europe.addCountry(l_france);
    l_europe.addCountry(l_germany);
    l_europe.addCountry(l_uk);
    l_europe.addCountry(l_iceland);

    l_greenland.addNeighbor(l_iceland);

    GameMap l_gamemap = new GameMap();
    l_gamemap.addContinent(l_europe);
    l_gamemap.addContinent(l_northAmerica);

    Player l_player1 = new Player("Player1");
    Player l_player2 = new Player("Player2");

    l_canada.setOwner(l_player1);
    l_usa.setOwner(l_player1);
    l_mexico.setOwner(l_player1);
    l_greenland.setOwner(l_player1);

    l_france.setOwner(l_player2);
    l_spain.setOwner(l_player2);
    l_germany.setOwner(l_player2);
    l_portugal.setOwner(l_player2);
    l_uk.setOwner(l_player2);
    l_iceland.setOwner(l_player2);

    l_usa.setArmies(10);
    l_canada.setArmies(2);

    l_germany.setArmies(5);
    l_france.setArmies(4);
    l_uk.setArmies(4);

    return l_gamemap;
  }
}
