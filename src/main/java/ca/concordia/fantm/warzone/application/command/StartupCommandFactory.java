package ca.concordia.fantm.warzone.application.command;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class StartupCommandFactory extends AbstractCommandFactory {

  private static final Map<String, Class<? extends Command>> COMMAND_MAP =
      new ConcurrentHashMap<>();

  static {
    COMMAND_MAP.put("quit", QuitCommand.class);

    COMMAND_MAP.put("test", TestCommand.class);
  }

  @Override
  protected Class<? extends Command> getCommandClass(String p_commandName) {
    return COMMAND_MAP.get(p_commandName);
  }
}
