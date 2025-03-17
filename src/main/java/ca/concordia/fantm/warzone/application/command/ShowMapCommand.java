package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.commandfactory.AbstractCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.application.context.MapEditorContext;
import ca.concordia.fantm.warzone.application.state.*;
import ca.concordia.fantm.warzone.domain.service.GameplayService;
import java.util.List;

/** This command class that shows the game map stored in the game context. */
public class ShowMapCommand extends AbstractCommand {

  /**
   * The unique name identifier for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory} during command
   * registration.
   */
  public static final String COMMAND_NAME = "showmap";

  /**
   * The syntax description for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory}
   */
  public static final String SYNTAX_DESCRIPTION = "showmap";

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  private final MapEditorContext d_mapEditorContext;
  private final GameplayService d_gameplayService;

  /**
   * Construct a ShowmapCommand
   *
   * @param p_parameters list of parameter
   * @param p_option list of option
   * @throws IllegalArgumentException If the parameters or options are invalid
   */
  public ShowMapCommand(List<String> p_parameters, List<Option> p_option)
      throws IllegalArgumentException {
    this(
        p_parameters,
        p_option,
        GameContext.getInstance(),
        MapEditorContext.getInstance(),
        new GameplayService(GameplayContext.getInstance()));
  }

  /**
   * Construct a ShowmapCommand, using a specific game context.
   *
   * @param p_parameters list of parameters
   * @param p_option list of options
   * @param p_gameContext game context p_mapEditorContext
   * @param p_mapEditorContext map editor context
   * @param p_gameplayService gameplay service
   * @throws IllegalArgumentException if the parameters or options are invalid
   */
  public ShowMapCommand(
      List<String> p_parameters,
      List<Option> p_option,
      GameContext p_gameContext,
      MapEditorContext p_mapEditorContext,
      GameplayService p_gameplayService)
      throws IllegalArgumentException {
    super(p_parameters, p_option);
    this.d_gameContext = p_gameContext;
    this.d_mapEditorContext = p_mapEditorContext;
    this.d_gameplayService = p_gameplayService;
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
          "The '"
              + COMMAND_NAME
              + "' command does not accept parameters. Provided parameters: "
              + p_parameters);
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
          "The '"
              + COMMAND_NAME
              + "' command does not accept options. Provided options: "
              + p_options);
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
    if (p_currentState instanceof MapEditorState) {
      d_gameContext.addMessage(d_mapEditorContext.getMap().getEdgeList());
    } else if (p_currentState instanceof LobbyState) {
      d_gameContext.addMessage(d_gameplayService.showMap());
    } else if (p_currentState instanceof IssueOrdersState) {
      d_gameContext.addMessage(d_gameplayService.showMap());
    }

    d_logger.log(List.of("[" + p_currentState.getPhase() + " Phase] Map displayed."));
    return p_currentState;
  }
}
