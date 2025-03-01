package ca.concordia.fantm.warzone.application.commandfactory;

import ca.concordia.fantm.warzone.application.command.AssignCountriesCommand;
import ca.concordia.fantm.warzone.application.command.GamePlayerCommand;
import ca.concordia.fantm.warzone.application.command.QuitCommand;
import ca.concordia.fantm.warzone.application.command.ShowMapCommand;
import java.util.Set;

/**
 * Factory class for creating startup-related commands.
 *
 * <p>The {@code StartupCommandFactory} maintains a registry of available commands and provides a
 * method to retrieve the corresponding command class based on the command name.
 */
public class StartupCommandFactory extends AbstractCommandFactory {

  /** Constructs a new {@code StartupCommandFactory}. */
  public StartupCommandFactory() {
    super(
        Set.of(
            QuitCommand.class,
            GamePlayerCommand.class,
            AssignCountriesCommand.class,
            ShowMapCommand.class));
  }
}
