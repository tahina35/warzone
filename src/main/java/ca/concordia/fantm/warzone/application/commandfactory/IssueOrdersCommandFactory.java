package ca.concordia.fantm.warzone.application.commandfactory;

import ca.concordia.fantm.warzone.application.command.*;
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
            ShowMapCommand.class,
            IssueBlockadeCommand.class,
            LoadGameCommand.class,
            SaveGameCommand.class));
  }
}
