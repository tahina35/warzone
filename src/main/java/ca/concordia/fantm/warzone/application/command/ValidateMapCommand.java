package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.commandfactory.AbstractCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.MapEditorContext;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.exceptions.InvalidMapException;
import ca.concordia.fantm.warzone.domain.service.ValidateMapService;
import java.util.List;

/**
 * Command class for validating the current game map.
 *
 * <p>The {@code ValidateMapCommand} checks the integrity of the game map stored in {@link
 * MapEditorContext}. It verifies that the map is connected, has a minimum number of countries, and
 * does not contain empty continents. Any validation errors are logged in the {@link GameContext}.
 *
 * <p>This command does not modify the game state but provides feedback on whether the map is
 * suitable for gameplay.
 */
public class ValidateMapCommand extends AbstractCommand {

  /**
   * The unique name identifier for this command.
   *
   * <p>This identifier is used in the command factory to register the command.
   */
  public static final String COMMAND_NAME = "validatemap";

  /**
   * The syntax description for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory}
   */
  public static final String SYNTAX_DESCRIPTION = "validatemap";

  /** The validation service that checks the game map for errors. */
  private final ValidateMapService d_validateMapService;

  /** The map editor context that holds the current game map being edited. */
  private final MapEditorContext d_mapEditorContext;

  /** The game context used for logging messages and errors. */
  private final GameContext d_gameContext;

  /**
   * Constructs a {@code ValidateMapCommand} with the provided parameters and options.
   *
   * <p>This constructor uses the default instances of {@link ValidateMapService}, {@link
   * MapEditorContext}, and {@link GameContext}.
   *
   * @param p_parameters The list of parameters for the command (should be empty).
   * @param p_options The list of options for the command (should be empty).
   * @throws IllegalArgumentException If invalid parameters or options are provided.
   */
  public ValidateMapCommand(List<String> p_parameters, List<Option> p_options)
      throws IllegalArgumentException {
    this(
        p_parameters,
        p_options,
        new ValidateMapService(),
        MapEditorContext.getInstance(),
        GameContext.getInstance());
  }

  /**
   * Constructs a {@code ValidateMapCommand} with the specified dependencies.
   *
   * <p>This constructor is primarily used for dependency injection and testing.
   *
   * @param p_parameters The list of parameters for the command.
   * @param p_options The list of options for the command.
   * @param p_validateMapService The {@link ValidateMapService} responsible for validation logic.
   * @param p_mapEditorContext The {@link MapEditorContext} that stores the game map.
   * @param p_gameContext The {@link GameContext} for logging validation results.
   * @throws IllegalArgumentException If the parameters or options are invalid.
   */
  public ValidateMapCommand(
      List<String> p_parameters,
      List<Option> p_options,
      ValidateMapService p_validateMapService,
      MapEditorContext p_mapEditorContext,
      GameContext p_gameContext)
      throws IllegalArgumentException {
    super(p_parameters, p_options);
    this.d_validateMapService = p_validateMapService;
    this.d_mapEditorContext = p_mapEditorContext;
    this.d_gameContext = p_gameContext;
  }

  /**
   * Validates that no parameters are provided for the command.
   *
   * <p>The "validatemap" command does not accept any parameters. If parameters are provided, an
   * {@link IllegalArgumentException} is thrown.
   *
   * @param p_parameters The list of parameters to validate.
   * @throws IllegalArgumentException If parameters are provided.
   */
  @Override
  protected void validateParameters(List<String> p_parameters) throws IllegalArgumentException {
    if (p_parameters != null && !p_parameters.isEmpty()) {
      throw new IllegalArgumentException(
          "Invalid '" + COMMAND_NAME + "' command: Expected zero parameters.");
    }
  }

  /**
   * Validates that no options are provided for the command.
   *
   * <p>The "validatemap" command does not accept any options. If options are provided, an {@link
   * IllegalArgumentException} is thrown.
   *
   * @param p_options The list of options to validate.
   * @throws IllegalArgumentException If options are provided.
   */
  @Override
  protected void validateOptions(List<Option> p_options) throws IllegalArgumentException {
    if (p_options != null && !p_options.isEmpty()) {
      throw new IllegalArgumentException(
          "Invalid '" + COMMAND_NAME + "' command: Expected zero options.");
    }
  }

  /**
   * Executes the validation of the current game map.
   *
   * <p>This method retrieves the game map from {@link MapEditorContext} and validates it using
   * {@link ValidateMapService}. Any validation errors are logged in {@link GameContext}. If the map
   * is valid, a success message is added.
   *
   * <p>The command does not modify the game state but provides feedback on the validity of the map.
   *
   * @param p_currentState The current game state.
   * @return The updated game state (unchanged in this case).
   */
  @Override
  public GameState execute(GameState p_currentState) {
    GameMap l_gameMap = d_mapEditorContext.getMap();

    try {
      d_validateMapService.validate(l_gameMap);
      d_gameContext.addMessage("Map validation passed: No issues found.");
      d_logger.log(List.of("[" + p_currentState.getPhase() + " Phase] Passed map validation."));
    } catch (InvalidMapException e) {
      d_gameContext.addMessage("Validation failed: " + e.getMessage());
      d_logger.log(List.of("[" + p_currentState.getPhase() + " Phase] Failed map validation."));
    }

    return p_currentState;
  }
}
