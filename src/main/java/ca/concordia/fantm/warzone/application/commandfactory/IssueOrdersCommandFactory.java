package ca.concordia.fantm.warzone.application.commandfactory;

import ca.concordia.fantm.warzone.application.command.DoneCommand;
import ca.concordia.fantm.warzone.application.command.IssueAdvanceCommand;
import ca.concordia.fantm.warzone.application.command.IssueAirliftCommand;
import ca.concordia.fantm.warzone.application.command.IssueBombCommand;
import ca.concordia.fantm.warzone.application.command.IssueDeployCommand;
import ca.concordia.fantm.warzone.application.command.IssueDiplomacyCommand;
import ca.concordia.fantm.warzone.application.command.QuitCommand;
import ca.concordia.fantm.warzone.application.command.ShowMapCommand;
import java.util.Set;

/** Factory class for creating commands to issue orders in the game. */
public class IssueOrdersCommandFactory extends AbstractCommandFactory {

  /** Constructs a new IssueOrdersCommandFactory with predefined command classes. */
  public IssueOrdersCommandFactory() {
    super(
        Set.of(
            IssueDeployCommand.class,
            IssueAdvanceCommand.class,
            IssueAirliftCommand.class,
            IssueDiplomacyCommand.class,
            IssueBombCommand.class,
            DoneCommand.class,
            QuitCommand.class,
            ShowMapCommand.class));
  }
}
