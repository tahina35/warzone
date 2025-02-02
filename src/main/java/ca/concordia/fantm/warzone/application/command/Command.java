package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.state.GameState;
import java.util.List;

/** Represents a command entered by the player in the game. */
public abstract class Command {
  protected String commandName;
  protected List<String> parameters;
  protected List<OptionPair> options;

  public Command(String commandName, List<String> parameters, List<OptionPair> options)
      throws InvalidCommandException {
    validateCommandName(commandName);
    validateParameters(parameters);
    validateOptions(options);
    this.commandName = commandName;
    this.parameters = parameters;
    this.options = options;
  }

  protected abstract void validateCommandName(String commandName) throws InvalidCommandException;

  protected abstract void validateParameters(List<String> parameters)
      throws InvalidCommandException;

  protected abstract void validateOptions(List<OptionPair> options) throws InvalidCommandException;

  @Override
  public String toString() {
    return "Command{"
        + "commandName='"
        + commandName
        + '\''
        + ",\n parameters="
        + parameters
        + ",\n options="
        + options
        + '}';
  }

  public abstract GameState execute(GameState p_currentState);
}
