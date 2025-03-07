package ca.concordia.fantm.warzone.application.commandfactory;

import java.util.Set;

/**
 * Factory class for creating the command related to displaying reinforcements of the players in the
 * game
 *
 * <p>The {@code DisplayAssignedReinforcementCommandFactory} maintains a registry of available
 * commands and provides a method to retrieve the corresponding command class based on the command
 * name.
 */
public class DisplayAssignedReinforcementCommandFactory extends AbstractCommandFactory {
  /** Constructs a new {@code IssueOrderCommandFactory}. */
  public DisplayAssignedReinforcementCommandFactory() {
    super(Set.of());
  }
}
