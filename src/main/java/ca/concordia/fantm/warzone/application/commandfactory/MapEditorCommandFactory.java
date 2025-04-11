package ca.concordia.fantm.warzone.application.commandfactory;

import ca.concordia.fantm.warzone.application.command.*;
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
            SaveMapCommand.class,
            ShowMapCommand.class,
            ValidateMapCommand.class,
            EditContinentCommand.class,
            EditCountryCommand.class,
            EditNeighborCommand.class,
            TournamentCommand.class,
            LoadGameCommand.class));
  }
}
