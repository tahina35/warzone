package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.commandfactory.AbstractCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.application.engine.GameMemento;
import ca.concordia.fantm.warzone.application.persistence.GameSaveManager;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.domain.contract.GameplayStorage;
import ca.concordia.fantm.warzone.infrastructure.FilePersistence;
import java.io.IOException;
import java.util.List;

/**
 * Command for saving the game
 *
 * <p>The {@code SaveGameCommand} validates input parameters and options, and saves the game.
 */
public class SaveGameCommand extends AbstractCommand {
  /**
   * The unique name identifier for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory} during command
   * registration.
   */
  public static final String COMMAND_NAME = "savegame";

  /**
   * The syntax description for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory}
   */
  public static final String SYNTAX_DESCRIPTION = "savegame <filename>";

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /** The game play storage containing players and map. */
  private final GameplayStorage d_gameplayStorage;

  /** The game save manager instance. */
  private final GameSaveManager d_gameSaveManager;

  /**
   * Constructs a new command with the specified parameters, and options.
   *
   * @param p_parameters the list of parameters
   * @param p_options the list of options
   * @throws IllegalArgumentException if the parameters, or options are invalid
   */
  public SaveGameCommand(List<String> p_parameters, List<Option> p_options)
      throws IllegalArgumentException {
    this(
        p_parameters,
        p_options,
        GameContext.getInstance(),
        GameplayContext.getInstance(),
        new FilePersistence());
  }

  /**
   * Constructs a savegame command with the specified parameters, options, and game context.
   *
   * @param p_parameters the list of parameters
   * @param p_options the list of options
   * @param p_gameContext game context p_mapEditorContext
   * @param p_gameplayStorage the game play storage
   * @param p_gameSaveManager the game save manager instance
   * @throws IllegalArgumentException if the parameters or options are invalid
   */
  public SaveGameCommand(
      List<String> p_parameters,
      List<Option> p_options,
      GameContext p_gameContext,
      GameplayStorage p_gameplayStorage,
      GameSaveManager p_gameSaveManager)
      throws IllegalArgumentException {
    super(p_parameters, p_options);
    this.d_gameplayStorage = p_gameplayStorage;
    this.d_gameSaveManager = p_gameSaveManager;
    this.d_gameContext = p_gameContext;
  }

  /**
   * Validate parameters of the savegame command
   *
   * @param p_parameters the parameters to validate
   * @throws IllegalArgumentException in case the parameters are not valid
   */
  @Override
  protected void validateParameters(List<String> p_parameters) throws IllegalArgumentException {
    if (p_parameters == null || p_parameters.size() != 1) {
      throw new IllegalArgumentException(
          "The '" + COMMAND_NAME + "' command expects a single parameter: the filename.");
    }
  }

  /**
   * Validates the options of game player command
   *
   * @param p_options the options to validate
   * @throws IllegalArgumentException in case the options are not valid
   */
  @Override
  protected void validateOptions(List<Option> p_options) throws IllegalArgumentException {
    if (p_options != null && !p_options.isEmpty()) {
      throw new IllegalArgumentException(
          "The '"
              + COMMAND_NAME
              + "' command does not accept options. Provided options: "
              + p_options);
    }
  }

  /**
   * Executes the command, adds a player to the game context player collection
   *
   * @param p_currentState the current game state
   * @return the updated game state
   */
  @Override
  public GameState execute(GameState p_currentState) {
    String l_fileName = d_parameters.get(0);

    GameMemento gameMemento = new GameMemento(p_currentState, d_gameplayStorage);
    try {
      d_gameSaveManager.saveGame(gameMemento, l_fileName);
      d_gameContext.addMessage("Game saved successfully!");
    } catch (IOException e) {
      d_gameContext.addError("Failed to save the game: " + e.getMessage());
    }

    return p_currentState;
  }
}
