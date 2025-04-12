package ca.concordia.fantm.warzone.application.command;

import static java.lang.String.*;

import ca.concordia.fantm.warzone.application.commandfactory.AbstractCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.MapEditorContext;
import ca.concordia.fantm.warzone.application.exceptions.MapStorageException;
import ca.concordia.fantm.warzone.application.exceptions.NoSuchMapException;
import ca.concordia.fantm.warzone.application.factory.DefaultMapStorageFactory;
import ca.concordia.fantm.warzone.application.factory.MapStorageFactory;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.infrastructure.DominationFileMapStorage;
import java.util.List;

/**
 * A command class that allows the user to edit the map. This commands loads a map from an existing
 * file or creates a new map from scratch if the file does not exist.
 */
public class EditMapCommand extends AbstractCommand {
  /**
   * The unique name identifier for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory} during command
   * registration.
   */
  public static final String COMMAND_NAME = "editmap";

  /**
   * The syntax description for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory}
   */
  public static final String SYNTAX_DESCRIPTION =
      "editmap <filename> -format <conquest | domination>";

  /** The map storage factory. */
  private final MapStorageFactory d_mapStorageFactory;

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  private final MapEditorContext d_mapEditorContext;
  private final MapStorage d_mapStorage;

  /**
   * Constructs an EditMapCommand with the specified parameters, and options.
   *
   * @param parameters the list of parameters
   * @param options the list of options
   * @throws IllegalArgumentException if the parameters or options are invalid
   */
  public EditMapCommand(List<String> parameters, List<Option> options)
      throws IllegalArgumentException {
    this(
        parameters,
        options,
        new DominationFileMapStorage(),
        new DefaultMapStorageFactory(),
        MapEditorContext.getInstance(),
        GameContext.getInstance());
  }

  /**
   * Constructs an edit map command with the specified parameters, options, and game context.
   *
   * @param p_parameters the list of parameters
   * @param p_options the list of options
   * @param p_mapLoader The {@link MapStorage} used to load maps.
   * @param p_mapStorageFactory The {@link MapStorageFactory} used create map storage instance.
   * @param p_mapEditorContext The {@link MapEditorContext} managing map editor state.
   * @param p_gameContext The {@link GameContext} managing game state.
   * @throws IllegalArgumentException if the parameters or options are invalid
   */
  public EditMapCommand(
      List<String> p_parameters,
      List<Option> p_options,
      MapStorage p_mapLoader,
      MapStorageFactory p_mapStorageFactory,
      MapEditorContext p_mapEditorContext,
      GameContext p_gameContext)
      throws IllegalArgumentException {

    super(p_parameters, p_options);
    this.d_mapStorageFactory = p_mapStorageFactory;
    this.d_mapStorage = p_mapLoader;
    this.d_mapEditorContext = p_mapEditorContext;
    this.d_gameContext = p_gameContext;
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
   * Ensures that no options are provided for the "editmap" command.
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
   * Executes the "editmap" command.
   *
   * <p>This command loads a game map for editing. It retrieves the file name from the command
   * parameters, attempts to load the map from storage, and sets it in the map editor context. If
   * the specified map file is not found, a default empty map is loaded for editing. If a map
   * storage error occurs, an error message is added to the game context.
   *
   * @param p_currentState the current game state.
   * @return the current game state after executing the command.
   */
  @Override
  public GameState execute(GameState p_currentState) {
    String l_fileName = d_parameters.getFirst();

    try {
      String fileFormat = "";
      if (!d_options.isEmpty()) fileFormat = d_options.getFirst().getParameters().getFirst();

      GameMap l_map = d_mapStorageFactory.create(fileFormat).load(l_fileName);
      d_mapEditorContext.setMap(l_map);
      d_gameContext.addMessage("Successfully loaded map file '" + l_fileName + "' for editing.");
      d_logger.log("Loaded map '" + l_fileName + "' for editing.", p_currentState.getPhase());
    } catch (NoSuchMapException p_exception) {
      d_mapEditorContext.setMap(new GameMap());
      d_gameContext.addMessage(
          "Map file '"
              + l_fileName
              + "' not found. A default empty map has been loaded for editing.");
      d_logger.log("Loaded a default empty map for editing.", p_currentState.getPhase());
    } catch (MapStorageException p_exception) {
      d_gameContext.addError(p_exception.getMessage());
    }

    return p_currentState;
  }
}
