package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.state.GameContext;
import ca.concordia.fantm.warzone.application.state.GameState;
import java.util.List;

public class TestCommand extends Command {

  private final GameContext d_gameContext;

  public TestCommand(String commandName, List<String> parameters, List<OptionPair> options)
      throws InvalidCommandException {
    this(commandName, parameters, options, GameContext.getInstance());
  }

  public TestCommand(
      String commandName,
      List<String> parameters,
      List<OptionPair> options,
      GameContext p_gameContext)
      throws InvalidCommandException {
    super(commandName, parameters, options);
    this.d_gameContext = p_gameContext;
  }

  @Override
  protected void validateCommandName(String commandName) throws InvalidCommandException {
    if (!"test".equals(commandName)) {
      throw new InvalidCommandException("Invalid command name.");
    }
  }

  @Override
  protected void validateParameters(List<String> parameters) throws InvalidCommandException {
    if (parameters.size() != 2) {
      throw new InvalidCommandException("Invalid command parameters.");
    }
  }

  @Override
  protected void validateOptions(List<OptionPair> options) throws InvalidCommandException {
    for (OptionPair option : options) {
      if (!"option1".equals(option.optionName()) && !"option2".equals(option.optionName())) {
        throw new InvalidCommandException("Invalid command options.");
      }
      if ("option1".equals(option.optionName())) {
        if (option.parameters().size() != 1) {
          throw new InvalidCommandException("Invalid command options.");
        }
      } else if ("option2".equals(option.optionName())) {
        if (option.parameters().size() != 2) {
          throw new InvalidCommandException("Invalid command options.");
        }
      }
    }
  }

  @Override
  public GameState execute(GameState p_currentState) {
    d_gameContext.addMessage(this.toString());
    return p_currentState;
  }
}
