package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.MapEditorContext;
import ca.concordia.fantm.warzone.application.exceptions.MapStorageException;
import ca.concordia.fantm.warzone.application.factory.DefaultMapStorageFactory;
import ca.concordia.fantm.warzone.application.factory.MapStorageFactory;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.exceptions.InvalidMapException;
import ca.concordia.fantm.warzone.domain.service.ValidateMapService;
import java.util.List;

/**
 * SaveMapCommand class. A command class that allows the user to save the map into a file. This
 * command saves a GameMap object into a file in a "Domination" map format.
 */
public class SaveMapCommand extends AbstractCommand {
  /** The unique name identifier for this command. */
  public static final String COMMAND_NAME = "savemap";

  /** The syntax description for this command. */
  public static final String SYNTAX_DESCRIPTION =
      "savemap <filename> -format <conquest | domination>";

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /** The map storage factory. */
  private final MapStorageFactory d_mapStorageFactory;

  /** Validate map service. */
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
        new DefaultMapStorageFactory(),
        GameContext.getInstance(),
        new ValidateMapService());
  }

  /**
   * Constructs a save map command with the specified dependencies.
   *
   * @param p_parameters the list of parameters
   * @param p_options the list of options
   * @param p_mapStorageFactory The {@link MapStorageFactory} used to create the {@link MapStorage}.
   * @param p_gameContext The {@link GameContext} managing game state.
   * @param p_validateMapService The {@link ValidateMapService} used to validate the map.
   * @throws IllegalArgumentException if the command name, parameters, or options are invalid
   */
  public SaveMapCommand(
      List<String> p_parameters,
      List<Option> p_options,
      MapStorageFactory p_mapStorageFactory,
      GameContext p_gameContext,
      ValidateMapService p_validateMapService)
      throws IllegalArgumentException {

    super(p_parameters, p_options);
    d_mapStorageFactory = p_mapStorageFactory;
    d_gameContext = p_gameContext;
    d_validateMapService = p_validateMapService;
    this.d_options = p_options;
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
    if (p_options.size() > 1) {
      throw new IllegalArgumentException(
          "The '" + COMMAND_NAME + "' command expects a single parameter: the file format.");
    }
    if (p_options.size() == 1) {
      String l_optionName = p_options.getFirst().getOptionName();
      if (!"format".equals(l_optionName)) {
        throw new IllegalArgumentException(
            "Invalid option: '" + l_optionName + "'. Allowed option is 'format'.");
      }

      String l_optionValue = p_options.getFirst().getParameters().getFirst();
      if (!"conquest".equals(l_optionValue) && !"domination".equals(l_optionValue)) {
        throw new IllegalArgumentException(
            "Invalid option parameter: '"
                + l_optionValue
                + "'. Allowed options are 'domination' or 'conquest'.");
      }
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

      String fileFormat = "";
      if (!d_options.isEmpty()) {
        fileFormat = d_options.getFirst().getParameters().getFirst();
      }

      d_mapStorageFactory.create(fileFormat).save(l_fileName);
      d_gameContext.addMessage("Successfully saved map file '" + l_fileName + "'.");
      d_logger.log("Saved map file " + l_fileName + ".", p_currentState.getPhase());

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
