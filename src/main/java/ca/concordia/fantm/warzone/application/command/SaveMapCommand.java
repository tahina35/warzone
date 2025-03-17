package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.MapEditorContext;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.application.storage.MapStorageException;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.exceptions.InvalidMapException;
import ca.concordia.fantm.warzone.domain.service.ValidateMapService;
import ca.concordia.fantm.warzone.infrastructure.DominationFileMapStorage;
import java.util.List;

/**
 * SaveMapCommand class. A command class that allows the user to save the map into a file. This
 * command saves a GameMap object into a file in a "Domination" map format.
 */
public class SaveMapCommand extends AbstractCommand {
  /** The unique name identifier for this command. */
  public static final String COMMAND_NAME = "savemap";

  /** The syntax description for this command. */
  public static final String SYNTAX_DESCRIPTION = "savemap <filename>";

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  private final MapStorage d_mapStorage;
  private final ValidateMapService d_validateMapService;

  /**
   * Constructs a new command with the specified name, parameters, and options.
   *
   * @param p_parameters the list of parameters
   * @param p_options the list of options
   * @throws IllegalArgumentException if the command name, parameters, or options are invalid
   */
  public SaveMapCommand(List<String> p_parameters, List<Option> p_options)
      throws IllegalArgumentException {
    this(
        p_parameters,
        p_options,
        new DominationFileMapStorage(),
        GameContext.getInstance(),
        new ValidateMapService());
  }

  /**
   * Constructs a save map command with the specified dependencies.
   *
   * @param p_parameters the list of parameters
   * @param p_options the list of options
   * @param p_mapStorage The {@link MapStorage} used to save maps.
   * @param p_gameContext The {@link GameContext} managing game state.
   * @param p_validateMapService The {@link ValidateMapService} used to validate the map.
   * @throws IllegalArgumentException if the command name, parameters, or options are invalid
   */
  public SaveMapCommand(
      List<String> p_parameters,
      List<Option> p_options,
      MapStorage p_mapStorage,
      GameContext p_gameContext,
      ValidateMapService p_validateMapService)
      throws IllegalArgumentException {

    super(p_parameters, p_options);
    d_mapStorage = p_mapStorage;
    d_gameContext = p_gameContext;
    d_validateMapService = p_validateMapService;
  }

  /**
   * Validates that exactly one parameter is provided.
   *
   * @param p_parameters the list of parameters
   * @throws IllegalArgumentException if the parameter count is incorrect
   */
  @Override
  protected void validateParameters(List<String> p_parameters) throws IllegalArgumentException {
    if (p_parameters == null || p_parameters.size() != 1) {
      throw new IllegalArgumentException(
          "Invalid parameters for '"
              + COMMAND_NAME
              + "' command. Expected exactly 1 parameter, but received "
              + (p_parameters == null ? "none" : p_parameters.size())
              + ".");
    }
  }

  /**
   * Ensures that no options are provided for the "savemap" command.
   *
   * @param p_options the list of options
   * @throws IllegalArgumentException if an option is invalid or has an incorrect number of
   *     parameters
   */
  @Override
  protected void validateOptions(List<Option> p_options) throws IllegalArgumentException {
    if (p_options != null && !p_options.isEmpty()) {
      throw new IllegalArgumentException(
          "The '" + COMMAND_NAME + "' command does not expect any options.");
    }
  }

  /**
   * Executes the "savemap" command.
   *
   * <p>This command saves the content of the {@link GameMap}. It retrieves the file name from the
   * command parameters, validates the map, and attempts to save it.
   *
   * @param p_currentState the current game state.
   * @return the current game state after executing the command.
   */
  @Override
  public GameState execute(GameState p_currentState) {
    String l_fileName = d_parameters.getFirst();
    GameMap gameMap = MapEditorContext.getInstance().getMap();
    try {
      d_validateMapService.validate(gameMap);

      d_mapStorage.save(l_fileName);
      d_gameContext.addMessage("Successfully saved map file '" + l_fileName + "'.");
      d_logger.log(
          List.of(
              String.format(
                  "[%s phase] Saved map file %s.", p_currentState.getPhase(), l_fileName)));

    } catch (InvalidMapException p_exception) {
      d_gameContext.addError("Map validation failed: " + p_exception.getMessage());
      return p_currentState;

    } catch (MapStorageException p_exception) {
      d_gameContext.addError("Failed to save map: " + p_exception.getMessage());
      return p_currentState;
    }

    return p_currentState;
  }
}
