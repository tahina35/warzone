package ca.concordia.fantm.warzone.application.commandfactory;

import ca.concordia.fantm.warzone.application.command.EditContinentCommand;
import ca.concordia.fantm.warzone.application.command.EditCountryCommand;
import ca.concordia.fantm.warzone.application.command.EditMapCommand;
import ca.concordia.fantm.warzone.application.command.EditNeighborCommand;
import ca.concordia.fantm.warzone.application.command.LoadMapCommand;
import ca.concordia.fantm.warzone.application.command.QuitCommand;
import ca.concordia.fantm.warzone.application.command.ShowMapCommand;
import java.util.Set;

/** Factory class responsible for creating command instances related to map editing. */
public class MapEditorCommandFactory extends AbstractCommandFactory {

  /** Constructs a new {@code MapEditorCommandFactory}. */
  public MapEditorCommandFactory() {
    super(
        Set.of(
            QuitCommand.class,
            LoadMapCommand.class,
            EditMapCommand.class,
            ShowMapCommand.class,
            EditContinentCommand.class,
            EditCountryCommand.class,
            EditNeighborCommand.class));
  }
}
