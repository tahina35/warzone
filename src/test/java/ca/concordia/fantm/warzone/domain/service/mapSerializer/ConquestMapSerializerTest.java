package ca.concordia.fantm.warzone.domain.service.mapSerializer;

import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.exceptions.MapSerializationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConquestMapSerializerTest {

    private MapSerializer mapSerializer;

    @BeforeEach
    void setUp() {
        mapSerializer = new ConquestMapSerializer();
    }

    @Test
    void testSerialize_successful() throws MapSerializationException {
        GameMap l_map = createGameMap();
        String l_expectedMapContent =
                """
                [Map]
                
                [Continents]
                Europe=6
                North_America=5
                
                [Territories]
                Portugal,,,Europe,Spain
                Spain,,,Europe,Portugal,France
                France,,,Europe,Spain,Germany,United_Kingdom
                Germany,,,Europe,France
                United_Kingdom,,,Europe,France,Iceland
                Iceland,,,Europe,United_Kingdom,Greenland
                Greenland,,,North_America,Canada,Iceland
                Canada,,,North_America,Greenland,United_States_of_America
                United_States_of_America,,,North_America,Canada,Mexico
                Mexico,,,North_America,United_States_of_America""";

        String l_actualMapContent = mapSerializer.serialize(l_map);
        assertThat(l_actualMapContent, is(l_expectedMapContent));
    }

    @Test
    void testDeserialize_successful() throws MapSerializationException {
        String mapContent = """
               [Map]
               image=world.bmp
               wrap=yes
               scroll=horizontal
               author=Your name
               warn=yes
   
               [Continents]
               North America=5
               South America=2
               Africa=3
               Europe=5
               Asia=7
               Australia=2
   
               [Territories]
               Siam,270,139,Asia,China,India,Indonesia
               Japan,322,104,Asia,Kamchatka,Mongolia
               Ural,241,68,Asia,Siberia,China,Afghanistan,Ukraine
               """;

        GameMap gameMap = mapSerializer.deserialize(mapContent);
        assertThat(gameMap.getContinents().size(), is(6));
        assertThat(gameMap.getCountry("Japan").getNeighbors().size(), is(2));
        assertThat(gameMap.getCountry("Ural").getNeighbors().size(), is(4));
    }

    @Test
    void testDeserialize_invalidMetadata() {
        String mapContent =
                """
                    [Map]
                    image=world.bmp
                    @@3dewq#!
        
                    [Continents]
                    North America=5
                    South America=2
                    Africa=3
                    Europe=5
                    Asia=7
                    Australia=2
        
                    [Territories]
                    Siam,270,139,Asia,China,India,Indonesia
                    Japan,322,104,Asia,Kamchatka,Mongolia
                    Ural,241,68,Asia,Siberia,China,Afghanistan,Ukraine
                    """;

        MapSerializationException thrownException =
                assertThrows(MapSerializationException.class, () -> mapSerializer.deserialize(mapContent));
        assertThat(thrownException.getMessage(), is("Unexpected characters '@@3dewq#!' at line 3."));
    }

    @Test
    void testDeserialize_WrongSectionOrder() throws MapSerializationException {
        String mapContent =
                """
                    [Map]


                    [Territories]
                    Siam,270,139,Asia,China,India,Indonesia
                    Japan,322,104,Asia,Kamchatka,Mongolia
                    Ural,241,68,Asia,Siberia,China,Afghanistan,Ukraine
                    
                    [Continents]
                    North America=5
                    South America=2
                    Africa=3
                    """;

        MapSerializationException thrownException =
                assertThrows(MapSerializationException.class, () -> mapSerializer.deserialize(mapContent));
        assertThat(thrownException.getMessage(), is("Continent 'Asia' does not exist at line 5."));
    }

    @Test
    void testDeserialize_UnexpectedCharacters() throws MapSerializationException {
        String mapContent =
                """
                   [Map]
                   image=world.bmp
        
                   [Continents]
                   North America=5
                   South America=2
                   Africa=3
                   Europe=5
                   Asia=7
                   Australia, Another random @#d...
        
                   [Territories]
                   Siam,270,139,Asia,China,India,Indonesia
                   Japan,322,104,Asia,Kamchatka,Mongolia
                   Ural,241,68,Asia,Siberia,China,Afghanistan,Ukraine
                   """;

        MapSerializationException thrownException =
                assertThrows(MapSerializationException.class, () -> mapSerializer.deserialize(mapContent));
        assertThat(
                thrownException.getMessage(), is("Missing value(s) at line 10."));
    }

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

        return l_gamemap;
    }
  
}