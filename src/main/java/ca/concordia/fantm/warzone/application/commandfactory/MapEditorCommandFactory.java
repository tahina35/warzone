package ca.concordia.fantm.warzone.application.commandfactory;

import ca.concordia.fantm.warzone.application.command.AbstractCommand;
import ca.concordia.fantm.warzone.application.command.EditContinentCommand;
import ca.concordia.fantm.warzone.application.command.EditCountryCommand;
import ca.concordia.fantm.warzone.application.command.EditMapCommand;
import ca.concordia.fantm.warzone.application.command.EditNeighborCommand;
import ca.concordia.fantm.warzone.application.command.LoadMapCommand;
import ca.concordia.fantm.warzone.application.command.QuitCommand;
import ca.concordia.fantm.warzone.application.command.ShowMapCommand;
import java.util.LinkedHashMap;
import java.util.Map;

/** Factory class responsible for creating command instances related to map editing. */
public class MapEditorCommandFactory extends AbstractCommandFactory {

  private static final Map<String, Class<? extends AbstractCommand>> COMMAND_MAP =
      new LinkedHashMap<>();

  /** Constructs a new {@code MapEditorCommandFactory}. */
  public MapEditorCommandFactory() {
    super();
  }

  static {
    COMMAND_MAP.put("quit", QuitCommand.class);
    COMMAND_MAP.put("loadmap", LoadMapCommand.class);
    COMMAND_MAP.put("editmap", EditMapCommand.class);
    COMMAND_MAP.put("showmap", ShowMapCommand.class);
    COMMAND_MAP.put("editcontinent", EditContinentCommand.class);
    COMMAND_MAP.put("editcountry", EditCountryCommand.class);
    COMMAND_MAP.put("editneighbor", EditNeighborCommand.class);
  }

  @Override
  protected Class<? extends AbstractCommand> getCommandClass(String p_commandName) {
    return COMMAND_MAP.get(p_commandName);
  }
}
