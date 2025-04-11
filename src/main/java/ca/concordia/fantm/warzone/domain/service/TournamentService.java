package ca.concordia.fantm.warzone.domain.service;

import ca.concordia.fantm.warzone.application.exceptions.MapStorageException;
import ca.concordia.fantm.warzone.application.logger.LogEntryBuffer;
import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.domain.exceptions.GameplayException;
import ca.concordia.fantm.warzone.domain.exceptions.InvalidMapException;
import ca.concordia.fantm.warzone.domain.exceptions.TournamentException;
import ca.concordia.fantm.warzone.domain.playerbehavior.PlayerBehaviorFactory;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Service class for managing tournament flow including game and map series operations. */
public class TournamentService {

  /** Gameplay service for controlling the game flow. */
  private final GameplayService d_gameplayService;

  /** Storage handler for map files. */
  private final MapStorage d_mapStorage;

  /** Service used to validate game maps. */
  private final ValidateMapService d_validateMapService;

  /** Factory for creating player behavior instances. */
  private final PlayerBehaviorFactory d_behaviorFactory;

  /** Storage for gameplay details, including players and current map. */
  private final GameplayStorage d_gameplayStorage;

  /** Logger for logging tournament events. */
  private final LogEntryBuffer d_logger = LogEntryBuffer.getInstance();

  /** List of game maps used in the tournament. */
  private final List<GameMap> d_maps;

  /** List of players participating in the tournament. */
  private final List<Player> d_players;

  /** List of game results recorded during the tournament. */
  private final List<GameResult> d_results;

  /** Number of games remaining in the tournament. */
  private int d_numGamesRemaining;

  /** Maximum rounds allowed per game. */
  private int d_maxRounds;

  /** Number of rounds remaining in the current game. */
  private int d_numRoundsRemaining;

  /** Indicates whether the tournament is currently active. */
  private boolean d_isTournamentActive;

  /** Indicates whether a game is currently active. */
  private boolean d_isGameActive;

  /** Indicates whether a map series is in progress. */
  private boolean d_isMapSeriesActive;

  /** Iterator for iterating over available maps. */
  private Iterator<GameMap> d_mapIterator;

  /** The current map being played. */
  private GameMap d_currentMap;

  /** Total number of games in the tournament. */
  private int d_numGames;

  /**
   * Constructor for TournamentService.
   *
   * @param p_gameplayService the gameplay service to handle game actions
   * @param p_mapStorage the storage for loading maps
   * @param p_validateMapService the service for map validation
   * @param p_behaviorFactory the factory to create player behavior instances
   * @param p_gameplayStorage storage to handle game state
   */
  public TournamentService(
      GameplayService p_gameplayService,
      MapStorage p_mapStorage,
      ValidateMapService p_validateMapService,
      PlayerBehaviorFactory p_behaviorFactory,
      GameplayStorage p_gameplayStorage) {
    this.d_gameplayService = p_gameplayService;
    this.d_mapStorage = p_mapStorage;
    this.d_validateMapService = p_validateMapService;
    this.d_behaviorFactory = p_behaviorFactory;
    this.d_gameplayStorage = p_gameplayStorage;

    this.d_maps = new ArrayList<>();
    this.d_players = new ArrayList<>();
    this.d_results = new ArrayList<>();

    this.d_numGamesRemaining = 0;
    this.d_maxRounds = 50;
    this.d_numRoundsRemaining = 0;
    this.d_isTournamentActive = false;
    this.d_isGameActive = false;
    this.d_isMapSeriesActive = false;
    this.d_currentMap = null;
    this.d_numGames = 0;
  }

  /**
   * Starts a new tournament game.
   *
   * <p>Decrements the remaining game counter, resets game state, and assigns players to the current
   * map.
   *
   * @throws IllegalStateException if no games remain in the tournament.
   */
  public void startGame() {
    if (d_numGamesRemaining <= 0) {
      throw new IllegalStateException("No games remaining in tournament.");
    }
    this.d_numGamesRemaining--;

    this.d_numRoundsRemaining = d_maxRounds;

    d_gameplayService.reset();

    d_gameplayStorage.setMap(d_currentMap);
    for (Player l_player : d_players) {
      l_player.clearCountries();
      d_gameplayStorage.addPlayer(l_player);
    }

    try {
      d_gameplayService.assignCountries();
    } catch (GameplayException l_exception) {
      throw new RuntimeException(l_exception);
    }

    d_isGameActive = true;
    d_logger.log(
        String.format(
            "Starting tournament game %d on map %s.",
            d_numGames - d_numGamesRemaining, d_currentMap.getName()),
        "Tournament");
  }

  /**
   * Starts a new round for the current game.
   *
   * <p>Decrements the remaining round count and logs the event.
   *
   * @throws IllegalStateException if no rounds remain in the current game.
   */
  public void startRound() {
    if (d_numRoundsRemaining <= 0) {
      throw new IllegalStateException("No rounds remaining in current tournament game.");
    }
    d_numRoundsRemaining--;

    d_logger.log(
        String.format(
            "Starting tournament round %d of game %d on map %s.",
            d_maxRounds - d_numRoundsRemaining,
            d_numGames - d_numGamesRemaining,
            d_currentMap.getName()),
        "Tournament");
  }

  /**
   * Initiates the tournament by loading maps, validating them, and creating players.
   *
   * @param p_mapFiles List of map file paths.
   * @param p_playerBehaviors List of player behavior identifiers.
   * @param p_numGames Number of games per map series.
   * @param p_maxRounds Maximum rounds per game.
   * @throws TournamentException if the tournament fails to start due to map issues or invalid
   *     player behavior.
   */
  public void startTournament(
      List<String> p_mapFiles, List<String> p_playerBehaviors, int p_numGames, int p_maxRounds)
      throws TournamentException {
    d_maps.clear();
    d_players.clear();
    d_results.clear();

    for (String l_mapFile : p_mapFiles) {
      try {
        d_maps.add(d_mapStorage.load(l_mapFile));
      } catch (MapStorageException l_e) {
        throw new TournamentException(
            String.format("Failed to start tournament: %s", l_e.getMessage()));
      }
    }

    for (GameMap l_map : d_maps) {
      try {
        d_validateMapService.validate(l_map);
      } catch (InvalidMapException l_e) {
        throw new TournamentException(
            String.format("Failed to start tournament: %s", l_e.getMessage()));
      }
    }

    int l_minTotalCountryCount =
        d_maps.stream()
            .mapToInt(
                map ->
                    map.getContinents().stream()
                        .mapToInt(continent -> continent.getCountries().size())
                        .sum())
            .min()
            .orElse(0);

    if (p_playerBehaviors.size() > l_minTotalCountryCount) {
      throw new TournamentException(
          "Failed to start tournament: Cannot have more players than there are countries on a map.");
    }

    for (int i = 0; i < p_playerBehaviors.size(); i++) {
      String l_playerBehavior = p_playerBehaviors.get(i);
      try {
        d_players.add(
            new Player(
                l_playerBehavior + "_" + (i + 1), d_behaviorFactory.create(l_playerBehavior)));
      } catch (IllegalArgumentException l_exception) {
        throw new TournamentException("Failed to start tournament: Invalid player behavior.");
      }
    }

    this.d_mapIterator = d_maps.iterator();
    this.d_numGamesRemaining = p_numGames;
    this.d_maxRounds = p_maxRounds;
    this.d_numRoundsRemaining = p_maxRounds;
    this.d_isTournamentActive = true;
    this.d_numGames = p_numGames;

    d_logger.log(
        String.format(
            "Starting tournament with map files: %s, player behaviors: %s, number of games: %d, max rounds: %d.",
            p_mapFiles, p_playerBehaviors, p_numGames, p_maxRounds),
        "Tournament");
  }

  /**
   * Checks if the tournament is currently active.
   *
   * @return true if the tournament is active; false otherwise.
   */
  public boolean isTournamentActive() {
    return this.d_isTournamentActive;
  }

  /**
   * Handles actions when the tournament is over.
   *
   * <p>Logs the tournament's completion and summarizes the game results.
   */
  public void handleTournamentOver() {
    this.d_isTournamentActive = false;
    this.d_isMapSeriesActive = false;
    this.d_isGameActive = false;
    d_logger.log("Tournament is over.", "Tournament");

    if (!d_results.isEmpty()) {
      StringBuilder l_summary = new StringBuilder();
      l_summary.append("Tournament Results Summary:");

      for (GameResult result : d_results) {
        // Use "-" to denote a draw if getWinner() returns null.
        String winner = (result.getWinner() == null) ? "-" : result.getWinner();
        l_summary.append(
            String.format(
                "\n    Map: %s, Game: %s, Winner: %s",
                result.getMapName(), result.getGameNumber(), winner));
      }

      d_logger.log(l_summary.toString(), "Tournament Results");
    }
  }

  /**
   * Checks if the tournament is over.
   *
   * <p>The tournament is considered over when there are no maps left and no remaining games or
   * rounds.
   *
   * @return true if the tournament is over; false otherwise.
   */
  public boolean isTournamentOver() {
    return !this.d_mapIterator.hasNext()
        && !d_isMapSeriesActive
        && !d_isGameActive
        && this.d_numGamesRemaining <= 0
        && this.d_numRoundsRemaining <= 0;
  }

  /**
   * Retrieves a copy of the tournament game results.
   *
   * @return an unmodifiable list of game results.
   */
  public List<GameResult> getResults() {
    return List.copyOf(d_results);
  }

  /**
   * Checks if the current game is over.
   *
   * <p>A game is over if there are no rounds remaining or fewer than two players remain.
   *
   * @return true if the game is over; false otherwise.
   */
  public boolean isGameOver() {
    return this.d_numRoundsRemaining <= 0 || d_gameplayStorage.getPlayers().size() < 2;
  }

  /**
   * Handles the end of a game.
   *
   * <p>Records the game result, resets the round count, and deactivates the game.
   */
  public void handleGameOver() {
    List<Player> l_players = d_gameplayStorage.getPlayers();
    String l_mapName = d_currentMap.getName();
    String l_winner = l_players.size() == 1 ? l_players.getFirst().getName() : null;
    d_results.add(new GameResult(l_mapName, d_numGames - d_numGamesRemaining, l_winner));
    this.d_numRoundsRemaining = 0;
    d_isGameActive = false;
  }

  /**
   * Checks if a game is currently active.
   *
   * @return true if a game is active; false otherwise.
   */
  public boolean isGameActive() {
    return this.d_isGameActive;
  }

  /**
   * Checks if a map series is currently active.
   *
   * @return true if a map series is active; false otherwise.
   */
  public boolean isMapSeriesActive() {
    return this.d_isMapSeriesActive;
  }

  /**
   * Starts a new map series.
   *
   * <p>Updates the current map and resets game counters for the new series.
   *
   * @throws IllegalStateException if no maps are remaining in the tournament.
   */
  public void startMapSeries() {
    if (!this.d_mapIterator.hasNext()) {
      throw new IllegalStateException("No maps remaining in current tournament.");
    }

    this.d_isMapSeriesActive = true;
    this.d_currentMap = this.d_mapIterator.next();
    this.d_numGamesRemaining = this.d_numGames;
  }

  /**
   * Checks if the current map series is over.
   *
   * @return true if the map series is over; false otherwise.
   */
  public boolean isMapSeriesOver() {
    return d_isMapSeriesActive
        && !d_isGameActive
        && this.d_numGamesRemaining <= 0
        && this.d_numRoundsRemaining <= 0;
  }

  /** Handles the completion of the current map series. */
  public void handleMapSeriesOver() {
    this.d_isMapSeriesActive = false;
  }
}
