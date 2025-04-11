package ca.concordia.fantm.warzone.domain.service;

/** Represents a game result holding details such as map name, game number, and winner. */
public class GameResult {

  /** The name of the map where the game was played. */
  private final String d_mapName;

  /** The number of the game. */
  private final int d_gameNumber;

  /** The winner of the game. */
  private final String d_winner;

  /**
   * Constructs a new GameResult with the specified map name, game number, and winner.
   *
   * @param p_mapName the name of the map where the game was played
   * @param p_gameNumber the game number
   * @param p_winner the winner of the game
   */
  public GameResult(String p_mapName, int p_gameNumber, String p_winner) {
    this.d_mapName = p_mapName;
    this.d_gameNumber = p_gameNumber;
    this.d_winner = p_winner;
  }

  /**
   * Returns the map name.
   *
   * @return the map name
   */
  public String getMapName() {
    return d_mapName;
  }

  /**
   * Returns the game number.
   *
   * @return the game number
   */
  public int getGameNumber() {
    return d_gameNumber;
  }

  /**
   * Returns the winner of the game.
   *
   * @return the winner
   */
  public String getWinner() {
    return d_winner;
  }
}
