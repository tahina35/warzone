package ca.concordia.fantm.warzone.application.commandfactory;

import ca.concordia.fantm.warzone.application.command.AbstractCommand;
import ca.concordia.fantm.warzone.application.command.LoadMapCommand;
import ca.concordia.fantm.warzone.application.command.QuitCommand;
import ca.concordia.fantm.warzone.application.command.ShowMapCommand;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Factory class responsible for creating command instances related to map editing. It maintains a
 * mapping between command names and their corresponding command classes.
 */
public class MapEditorCommandFactory extends AbstractCommandFactory {

  /**
   * A mapping of command names to their corresponding command classes. This map is used to
   * instantiate the correct command based on user input.
   */
  private static final Map<String, Class<? extends AbstractCommand>> COMMAND_MAP =
      new LinkedHashMap<>();

  /** Constructs a new {@code MapEditorCommandFactory}. */
  public MapEditorCommandFactory() {
    super();
  }

  static {
    COMMAND_MAP.put("quit", QuitCommand.class);
    COMMAND_MAP.put("showmap", ShowMapCommand.class);
    COMMAND_MAP.put("loadmap", LoadMapCommand.class);
  }

  /**
   * Retrieves the command class associated with the specified command name.
   *
   * @param p_commandName the name of the command for which to retrieve the class
   * @return the {@code Class} object representing the command class, or {@code null} if not found
   */
  @Override
  protected Class<? extends AbstractCommand> getCommandClass(String p_commandName) {
    return COMMAND_MAP.get(p_commandName);
  }
}
