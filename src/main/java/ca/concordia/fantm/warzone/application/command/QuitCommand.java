package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.application.state.ShutdownState;
import java.util.List;

public class QuitCommand extends Command {

  public QuitCommand(String commandName, List<String> parameters, List<OptionPair> options)
      throws InvalidCommandException {
    super(commandName, parameters, options);
  }

  @Override
  protected void validateCommandName(String commandName) throws InvalidCommandException {
    if (!"quit".equals(commandName)) {
      throw new InvalidCommandException("Invalid command name.");
    }
  }

  @Override
  protected void validateParameters(List<String> parameters) throws InvalidCommandException {
    if (parameters != null && !parameters.isEmpty()) {
      throw new InvalidCommandException("Invalid command parameters.");
    }
  }

  @Override
  protected void validateOptions(List<OptionPair> options) throws InvalidCommandException {
    if (options != null && !options.isEmpty()) {
      throw new InvalidCommandException("Invalid command options.");
    }
  }

  @Override
  public GameState execute(GameState p_currentState) {
    return new ShutdownState();
  }
}
