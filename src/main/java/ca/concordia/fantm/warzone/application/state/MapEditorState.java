package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.command.AbstractCommand;
import ca.concordia.fantm.warzone.application.command.InvalidCommandException;
import ca.concordia.fantm.warzone.application.commandfactory.AbstractCommandFactory;
import ca.concordia.fantm.warzone.application.commandfactory.MapEditorCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.engine.GameInput;
import ca.concordia.fantm.warzone.application.engine.GameView;
import java.util.Collection;

/**
 * Represent the map editor state of the game responsible for processing commands related to map
 * editing.
 */
public class MapEditorState extends GameState implements MapDisplayable {

  /** The factory responsible for creating command instances. */
  private final AbstractCommandFactory d_commandFactory;

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /** Flag indicating whether map should be displayed */
  private boolean d_mapDisplayFlag;

  /**
   * Default constructor initializes with a {@link MapEditorCommandFactory} and singleton {@link
   * GameContext} instance.
   */
  public MapEditorState() {
    this(new MapEditorCommandFactory(), GameContext.getInstance());
  }

  /**
   * Constructs a MapEditorState with a specified command factory and game context.
   *
   * @param p_commandFactory The command factory used for processing game commands.
   * @param p_gameContext The game context maintaining game state.
   */
  protected MapEditorState(AbstractCommandFactory p_commandFactory, GameContext p_gameContext) {
    super();
    this.d_commandFactory = p_commandFactory;
    this.d_gameContext = p_gameContext;
    this.d_mapDisplayFlag = false;
  }

  /**
   * Returns the name of the current phase.
   *
   * @return a string representing the current phase.
   */
  @Override
  public String getPhase() {
    return "Map Editor";
  }

  /**
   * Accepts a GameView to render this state.
   *
   * @param p_view The game view used for rendering
   */
  @Override
  public void accept(GameView p_view) {
    p_view.render(this);
  }

  /**
   * Processes user input and executes the command.
   *
   * @param p_input The input received from the player.
   * @return The next state of the game based on the executed command.
   */
  @Override
  public GameState process(GameInput p_input) {
    AbstractCommand l_command;
    try {
      l_command = d_commandFactory.createCommand(p_input.getCommand());
    } catch (InvalidCommandException e) {
      d_gameContext.addError(e.getMessage());
      return this;
    }
    return l_command.execute(this);
  }

  /**
   * Returns command syntax descriptions for commands bound to this state.
   *
   * @return an empty list
   */
  @Override
  public Collection<String> getCommandSyntaxDescriptions() {
    return this.d_commandFactory.getCommandSyntaxDescriptions();
  }

  /** Enables the map display flag. */
  public void setMapDisplayFlag() {
    d_mapDisplayFlag = true;
  }

  /**
   * Retrieves and resets the map display flag.
   *
   * @return the previous flag state.
   */
  public boolean consumeMapDisplayFlag() {
    boolean l_temp = d_mapDisplayFlag;
    d_mapDisplayFlag = false;
    return l_temp;
  }
}
