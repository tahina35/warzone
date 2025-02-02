package ca.concordia.fantm.warzone.application.command;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class AbstractCommandFactory {

  protected abstract Class<? extends Command> getCommandClass(String p_commandName);

  public Command createCommand(String input) throws InvalidCommandException {
    if (input == null || input.trim().isEmpty()) {
      throw new InvalidCommandException("Empty command provided.");
    }

    List<String> tokens = Arrays.asList(input.trim().split("\\s+"));

    String commandName = tokens.get(0);
    Class<? extends Command> commandClass = getCommandClass(commandName);
    if (commandClass == null) {
      throw new InvalidCommandException("Invalid command: " + commandName);
    }

    // Parse parameters and options
    List<String> parameters = new ArrayList<>();
    List<OptionPair> options = new ArrayList<>();

    parseParametersAndOptions(tokens.subList(1, tokens.size()), parameters, options);

    try {
      return commandClass
          .getConstructor(String.class, List.class, List.class)
          .newInstance(commandName, parameters, options);
    } catch (Exception e) {
      throw new InvalidCommandException(
          "Failed to instantiate command: " + commandName + ". " + e.getMessage());
    }
  }

  private void parseParametersAndOptions(
      List<String> args, List<String> parameters, List<OptionPair> options)
      throws InvalidCommandException {
    Pattern optionPattern = Pattern.compile("-(\\w+)"); // Matches options like -flag1, -flag2
    boolean parsingOptions = false;
    String currentOption = null;
    List<String> currentValues = new ArrayList<>();

    for (String arg : args) {
      Matcher matcher = optionPattern.matcher(arg);

      if (matcher.matches()) {
        // If we were parsing an option before, store it as a separate occurrence
        if (currentOption != null) {
          options.add(new OptionPair(currentOption, currentValues));
        }

        // Start a new option
        currentOption = matcher.group(1);
        currentValues = new ArrayList<>();
        parsingOptions = true;
      } else if (parsingOptions && currentOption != null) {
        // Append value to the current option
        currentValues.add(arg);
      } else {
        // Parameters before the first option
        parameters.add(arg);
      }
    }

    // Store the last parsed option occurrence if any
    if (currentOption != null) {
      options.add(new OptionPair(currentOption, currentValues));
    }
  }
}
