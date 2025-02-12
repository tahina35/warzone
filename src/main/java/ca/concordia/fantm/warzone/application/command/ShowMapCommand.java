package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.MapEditorContext;
import ca.concordia.fantm.warzone.application.state.GameState;
import java.util.List;

/**
 * ShowMap command class. this class validate name, parameter and option before execution. It show
 * the gameMap stored in the game context in text form.
 */
public class ShowMapCommand extends AbstractCommand {

  private final GameContext d_gameContext;
  private final MapEditorContext d_mapEditorContext;

  /**
   * Construct a ShowmapCommand
   *
   * @param p_commandName name of the command
   * @param p_parameters list of parameter
   * @param p_option list of option
   * @throws IllegalArgumentException if the command name is invalid or some parameter/option were
   *     provided
   */
  public ShowMapCommand(String p_commandName, List<String> p_parameters, List<Option> p_option)
      throws IllegalArgumentException {
    this(
        p_commandName,
        p_parameters,
        p_option,
        GameContext.getInstance(),
        MapEditorContext.getInstance());
  }

  /**
   * Construct a ShowmapCommand, using a specific game context.
   *
   * @param p_commandName name of the command
   * @param p_parameters list of parameters
   * @param p_option list of options
   * @param p_gameContext game context p_mapEditorContext
   * @param p_mapEditorContext map editor context
   * @throws IllegalArgumentException if the command name is invalid or parameters/option were
   *     provided
   */
  public ShowMapCommand(
      String p_commandName,
      List<String> p_parameters,
      List<Option> p_option,
      GameContext p_gameContext,
      MapEditorContext p_mapEditorContext)
      throws IllegalArgumentException {
    super(p_commandName, p_parameters, p_option);
    this.d_gameContext = p_gameContext;
    this.d_mapEditorContext = p_mapEditorContext;
  }

  /**
   * Validates that the command name is 'showmap'
   *
   * @param p_commandName the provided command name
   * @throws IllegalArgumentException if the command name is not 'Showmap'
   */
  @Override
  protected void validateCommandName(String p_commandName) throws IllegalArgumentException {
    if (!"showmap".equals(p_commandName)) {
      throw new IllegalArgumentException(
          "Invalid command name: '" + p_commandName + "'. Expected command name is 'showmap'.");
    }
  }

  /**
   * Ensure no parameters are provided
   *
   * @param p_parameters list of parameters
   */
  @Override
  protected void validateParameters(List<String> p_parameters) throws IllegalArgumentException {
    if (p_parameters != null && !p_parameters.isEmpty()) {
      throw new IllegalArgumentException(
          "The 'showmap' command does not accept parameters. Provided parameters: " + p_parameters);
    }
  }

  /**
   * Ensure no options are provided
   *
   * @param p_options list of provided option
   */
  @Override
  protected void validateOptions(List<Option> p_options) throws IllegalArgumentException {
    if (p_options != null && !p_options.isEmpty()) {
      throw new IllegalArgumentException(
          "The 'showmap' command does not accept options. Provided options: " + p_options);
    }
  }

  /**
   * Executes the command, display the map as text using message to the game context
   *
   * @param p_currentState the current game state
   * @return the updated game state
   */
  @Override
  public GameState execute(GameState p_currentState) {
    d_gameContext.addMessage(d_mapEditorContext.getMap().getEdgeList());
    return p_currentState;
  }
}
