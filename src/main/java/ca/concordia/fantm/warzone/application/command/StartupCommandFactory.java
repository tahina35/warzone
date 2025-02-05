package ca.concordia.fantm.warzone.application.command;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Factory class responsible for creating instances of startup commands. It extends {@link
 * AbstractCommandFactory} and maintains a mapping of command names to their corresponding command
 * classes.
 */
public class StartupCommandFactory extends AbstractCommandFactory {

  /** A map storing command names as keys and their respective command class types as values. */
  private static final Map<String, Class<? extends AbstractCommand>> COMMAND_MAP =
      new LinkedHashMap<>();

  /** Constructs a new {@code StartupCommandFactory} instance. */
  public StartupCommandFactory() {
    super();
  }

  // Static block to initialize command mappings
  static {
    COMMAND_MAP.put("quit", QuitCommand.class);
    COMMAND_MAP.put("example", ExampleCommand.class);
    COMMAND_MAP.put("gameplayer", GamePlayerCommand.class);
  }

  /**
   * Retrieves the class type of the command associated with the given name.
   *
   * @param p_commandName the name of the command
   * @return the corresponding {@code Class} object of the command, or {@code null} if not found
   */
  @Override
  protected Class<? extends AbstractCommand> getCommandClass(String p_commandName) {
    return COMMAND_MAP.get(p_commandName);
  }
}
