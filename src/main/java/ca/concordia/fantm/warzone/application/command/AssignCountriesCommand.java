package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.application.context.MapEditorContext;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.application.state.GameplayState;
import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.Player;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Command for assigning countries to players
 *
 * <p>The {@code AssignCountriesCommand} validates input parameters, ensures the correct command name is
 * used, and assigns countries defined in {@link GameMap} to players. Upon successful execution, it
 * updates the {@link Player} with the loaded countries for each player.
 */
public class AssignCountriesCommand extends AbstractCommand {

  private final GameContext d_gameContext;

  private final GameplayContext d_gameplayContext;

  private final MapEditorContext d_mapEditorContext;

  public static String getCommandName() {
    return "assigncountries";
  }

  /**
   * Constructs a new command with the specified name, parameters, and options.
   *
   * @param p_commandName the name of the command
   * @param p_parameters the list of parameters
   * @param p_options the list of options
   * @throws IllegalArgumentException if the command name, parameters, or options are invalid
   */
  public AssignCountriesCommand(
      String p_commandName, List<String> p_parameters, List<Option> p_options)
      throws IllegalArgumentException {
    this(
        p_commandName,
        p_parameters,
        p_options,
        GameContext.getInstance(),
        MapEditorContext.getInstance(),
        GameplayContext.getInstance());
  }

  /**
   * Constructs a assignCountries command with the specified command name, parameters, options, and
   * game context.
   *
   * @param p_commandName the name of the command
   * @param p_parameters the list of parameters
   * @param p_options the list of options
   * @param p_gameContext the {@link GameContext} managing game state.
   * @param p_mapEditorContext the {@link MapEditorContext} managing game map
   * @param p_gameplayContext the {@link GameplayContext} managing gameplay state.
   * @throws IllegalArgumentException if the command name or parameters are invalid
   */
  public AssignCountriesCommand(
      String p_commandName,
      List<String> p_parameters,
      List<Option> p_options,
      GameContext p_gameContext,
      MapEditorContext p_mapEditorContext,
      GameplayContext p_gameplayContext)
      throws IllegalArgumentException {
    super(p_commandName, p_parameters, p_options);
    this.d_gameContext = p_gameContext;
    this.d_mapEditorContext = p_mapEditorContext;
    this.d_gameplayContext = p_gameplayContext;
  }

  /**
   * Validates the assigncountries command name
   *
   * @param p_commandName the command name to validate
   * @throws IllegalArgumentException if the command name is invalid.
   */
  @Override
  protected void validateCommandName(String p_commandName) throws IllegalArgumentException {
    if (!getCommandName().equals(p_commandName)) {
      throw new IllegalArgumentException(
          "Invalid command name: '"
              + p_commandName
              + "'. Expected command name is '"
              + getCommandName()
              + "'.");
    }
  }

  /**
   * Validate parameters of the assigncountries command
   *
   * @param p_parameters the parameters to validate
   * @throws IllegalArgumentException if the parameters are not valid
   */
  @Override
  protected void validateParameters(List<String> p_parameters) throws IllegalArgumentException {
    if (p_parameters != null && !p_parameters.isEmpty()) {
      throw new IllegalArgumentException(
          "The 'assigncountries' command does not accept parameters. Provided parameters: "
              + p_parameters);
    }
  }

  /**
   * Validates the options of assigncountries command
   *
   * @param p_options the options to validate
   * @throws IllegalArgumentException if the options are not valid
   */
  @Override
  protected void validateOptions(List<Option> p_options) throws IllegalArgumentException {
    if (p_options != null && !p_options.isEmpty()) {
      throw new IllegalArgumentException(
          "The 'assigncountries' command does not accept options. Provided options: " + p_options);
    }
  }

  /**
   * Executes the command, distribute countries randomly between the players
   *
   * @param p_currentState the current game state
   * @return the updated game state
   */
  @Override
  public GameState execute(GameState p_currentState) {

    var l_players = new ArrayList<>(d_gameplayContext.getPlayers());
    for (var l_player : l_players) l_player.clearCountries();

    var l_allContinents = d_mapEditorContext.getMap().getContinents();
    List<Country> l_allCountries = new ArrayList<>();

    for (Continent l_continent : l_allContinents) {
      l_allCountries.addAll(l_continent.getCountries());
    }

    Collections.shuffle(l_allCountries, new Random());

    int l_playerIndex = 0;
    int l_numPlayers = l_players.size();

    for (Country l_country : l_allCountries) {
      Player l_player = l_players.get(l_playerIndex);
      l_player.addCountry(l_country);

      l_playerIndex = (l_playerIndex + 1) % l_numPlayers;
    }

    //Display the players' countries
    for (var l_player : l_players) {
      d_gameContext.addMessage("Player: " + l_player.getName());
      d_gameContext.addMessage("Countries: ");
      for (var l_playerCountry : l_player.getCountries()) {
        d_gameContext.addMessage(l_playerCountry.getName());
      }
    }

    return p_currentState;
  }
}
