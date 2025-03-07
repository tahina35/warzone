package ca.concordia.fantm.warzone.application.commandfactory;

import ca.concordia.fantm.warzone.application.command.DoneCommand;
import ca.concordia.fantm.warzone.application.command.IssueDeployCommand;
import ca.concordia.fantm.warzone.application.command.QuitCommand;
import ca.concordia.fantm.warzone.application.command.ShowMapCommand;
import java.util.Set;

/**
 * Factory class for creating commands to issue orders in the game.
 *
 * <p>This factory is responsible for creating commands related to issuing orders, including
 * deploying orders, ending rounds, and quitting the game.
 */
public class IssueOrdersCommandFactory extends AbstractCommandFactory {

  /**
   * Constructs a new IssueOrdersCommandFactory with predefined command classes.
   *
   * <p>The factory is initialized with a set of command classes: {@link IssueDeployCommand}, {@link
   * DoneCommand}, and {@link QuitCommand}.
   */
  public IssueOrdersCommandFactory() {
    super(
        Set.of(
            IssueDeployCommand.class, DoneCommand.class, QuitCommand.class, ShowMapCommand.class));
  }
}
