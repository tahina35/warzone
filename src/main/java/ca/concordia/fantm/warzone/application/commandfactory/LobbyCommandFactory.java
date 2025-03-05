package ca.concordia.fantm.warzone.application.commandfactory;

import ca.concordia.fantm.warzone.application.command.AssignCountriesCommand;
import ca.concordia.fantm.warzone.application.command.GamePlayerCommand;
import ca.concordia.fantm.warzone.application.command.QuitCommand;
import ca.concordia.fantm.warzone.application.command.ShowMapCommand;
import java.util.Set;

/**
 * Factory class for creating lobby-related commands.
 *
 * <p>The {@link LobbyCommandFactory} maintains a registry of available commands and provides a
 * method to retrieve the corresponding command class based on the command name.
 */
public class LobbyCommandFactory extends AbstractCommandFactory {

  /** Constructs a new {@link LobbyCommandFactory}. */
  public LobbyCommandFactory() {
    super(
        Set.of(
            QuitCommand.class,
            GamePlayerCommand.class,
            AssignCountriesCommand.class,
            ShowMapCommand.class));
  }
}
