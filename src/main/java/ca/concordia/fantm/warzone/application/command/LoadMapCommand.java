package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.commandfactory.AbstractCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.application.exceptions.MapStorageException;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.application.state.LobbyState;
import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.exceptions.InvalidMapException;
import ca.concordia.fantm.warzone.domain.service.ValidateMapService;
import ca.concordia.fantm.warzone.infrastructure.DominationFileMapStorage;
import java.util.List;

/**
 * Command for loading a game map from a file.
 *
 * <p>The {@code LoadMapCommand} validates input parameters, ensures the correct command name is
 * used, and loads a {@link GameMap} using a {@link MapStorage}. Upon successful execution, it
 * updates the {@link GameplayContext} with the loaded map and transitions the game to a {@link
 * LobbyState}.
 */
public class LoadMapCommand extends AbstractCommand {
  /**
   * The unique name identifier for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory} during command
   * registration.
   */
  public static final String COMMAND_NAME = "loadmap";

  /**
   * The syntax description for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory}
   */
  public static final String SYNTAX_DESCRIPTION = "loadmap <filename>";

  private final MapStorage d_mapStorage;

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /** The instance of gameplay context, which holds the current game map state. */
  private final GameplayContext d_gameplayContext;

  /**
   * Instance of {@link ValidateMapService} that is responsible for validating the integrity of a
   * {@link GameMap}..
   */
  private final ValidateMapService d_validateMapService;

  /**
   * Constructs a {@code LoadMapCommand} with the parameters, and options. Uses a default {@link
   * DominationFileMapStorage}, {@link GameContext}, and {@link GameplayContext}.
   *
   * @param p_parameters The list of parameters for the command.
   * @param p_options The list of options for the command.
   * @throws IllegalArgumentException If the parameters or options are invalid.
   */
  public LoadMapCommand(List<String> p_parameters, List<Option> p_options)
      throws IllegalArgumentException {
    this(
        p_parameters,
        p_options,
        new DominationFileMapStorage(),
        GameContext.getInstance(),
        GameplayContext.getInstance(),
        new ValidateMapService());
  }

  /**
   * Constructs a {@code LoadMapCommand} with the specified dependencies.
   *
   * @param p_parameters The list of parameters for the command.
   * @param p_options The list of options for the command.
   * @param dMapLoader The {@link MapStorage} used to load maps.
   * @param p_gameContext The {@link GameContext} managing game state.
   * @param p_gameplayContext The {@link GameplayContext} managing gameplay state.
   * @param p_validateMapService The {@link ValidateMapService} used to validate the map.
   * @throws IllegalArgumentException If the parameters or options are invalid.
   */
  public LoadMapCommand(
      List<String> p_parameters,
      List<Option> p_options,
      MapStorage dMapLoader,
      GameContext p_gameContext,
      GameplayContext p_gameplayContext,
      ValidateMapService p_validateMapService)
      throws IllegalArgumentException {
    super(p_parameters, p_options);
    d_mapStorage = dMapLoader;
    this.d_gameContext = p_gameContext;
    this.d_gameplayContext = p_gameplayContext;
    this.d_validateMapService = p_validateMapService;
  }

  /**
   * Validates that exactly one parameter (the filename) is provided.
   *
   * @param p_parameters The list of parameters to validate.
   * @throws IllegalArgumentException If the number of parameters is incorrect.
   */
  @Override
  protected void validateParameters(List<String> p_parameters) throws IllegalArgumentException {
    if (p_parameters == null || p_parameters.size() != 1) {
      throw new IllegalArgumentException(
          "The '" + COMMAND_NAME + "' command expects a single parameter: the filename.");
    }
  }

  /**
   * Validates that no options are provided for the "loadmap" command.
   *
   * @param p_options The list of options to validate.
   * @throws IllegalArgumentException If options are provided.
   */
  @Override
  protected void validateOptions(List<Option> p_options) throws IllegalArgumentException {
    if (p_options != null && !p_options.isEmpty()) {
      throw new IllegalArgumentException(
          "The '" + COMMAND_NAME + "' command does not expect any options.");
    }
  }

  /**
   * Executes the "loadmap" command by loading a game map from the specified file.
   *
   * <p>If the map is successfully loaded, it is set in the {@link GameplayContext}, and a
   * transition to the {@link LobbyState} occurs. Otherwise, an error message is logged, and the
   * current game state remains unchanged.
   *
   * @param p_currentState The current game state.
   * @return The updated game state after executing the command.
   */
  @Override
  public GameState execute(GameState p_currentState) {
    String l_fileName = d_parameters.get(0);
    // TODO: Refactor: Move domain logic implemented below into a GameplayService::loadMap method
    try {
      GameMap l_map = d_mapStorage.load(l_fileName);
      d_validateMapService.validate(l_map);

      d_gameplayContext.reset();
      d_gameplayContext.setMap(l_map);
      d_gameContext.addMessage(
          "Successfully loaded map file '" + l_fileName + "'. Starting the game!");

      d_logger.log("Loaded map file " + l_fileName + "...", p_currentState.getPhase());

      return new LobbyState();

    } catch (MapStorageException p_exception) {
      d_gameContext.addError("Failed to load map: " + p_exception.getMessage());
      return p_currentState;

    } catch (InvalidMapException p_exception) {
      d_gameContext.addError("Map validation failed: " + p_exception.getMessage());
      return p_currentState;
    }
  }
}
