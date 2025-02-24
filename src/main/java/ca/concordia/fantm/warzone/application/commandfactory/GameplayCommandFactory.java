package ca.concordia.fantm.warzone.application.commandfactory;

import ca.concordia.fantm.warzone.application.command.QuitCommand;
import java.util.Set;

/**
 * Factory class for creating gameplay-related commands.
 *
 * <p>The {@code GameplayCommandFactory} maintains a registry of available commands and provides a
 * method to retrieve the corresponding command class based on the command name.
 */
public class GameplayCommandFactory extends AbstractCommandFactory {

  /** Constructs a new {@code GameplayCommandFactory}. */
  public GameplayCommandFactory() {
    super(Set.of(QuitCommand.class));
  }
}
