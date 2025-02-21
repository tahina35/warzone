package ca.concordia.fantm.warzone.application.commandfactory;

import ca.concordia.fantm.warzone.application.command.AbstractCommand;
import ca.concordia.fantm.warzone.application.command.InvalidCommandException;
import ca.concordia.fantm.warzone.application.command.Option;
import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Abstract factory class for creating command objects. Subclasses must provide an implementation
 * for {@link #getCommandClass(String)}.
 */
public abstract class AbstractCommandFactory {

  /** Protected constructor to prevent direct instantiation. */
  protected AbstractCommandFactory() {
    super();
  }

  /**
   * Retrieves the class type of the command corresponding to the given command name.
   *
   * @param p_commandName the name of the command
   * @return the class type of the command, or null if not found
   */
  protected abstract Class<? extends AbstractCommand> getCommandClass(String p_commandName);

  /**
   * Creates a command instance from the given input string.
   *
   * @param p_input the raw command input
   * @return a new Command instance
   * @throws InvalidCommandException if the input is invalid or command instantiation fails
   */
  public AbstractCommand createCommand(String p_input) throws InvalidCommandException {
    if (p_input == null || p_input.trim().isEmpty()) {
      throw new InvalidCommandException(
          "Command input is empty or null. Please provide a valid command.");
    }

    List<String> l_tokens = Arrays.asList(p_input.trim().split("\\s+"));

    String l_commandName = l_tokens.getFirst();
    Class<? extends AbstractCommand> l_commandClass = getCommandClass(l_commandName);
    if (l_commandClass == null) {
      throw new InvalidCommandException(
          "Unknown command '" + l_commandName + "'. Please check the command name and try again.");
    }

    List<String> l_parameters = parseParameters(l_tokens.subList(1, l_tokens.size()));
    List<Option> l_options = parseOptions(l_tokens.subList(1, l_tokens.size()));

    try {
      return l_commandClass
          .getConstructor(String.class, List.class, List.class)
          .newInstance(l_commandName, l_parameters, l_options);
    } catch (InvocationTargetException p_exception) {
      Throwable l_cause = p_exception.getCause();
      throw new InvalidCommandException(l_cause.getMessage());
    } catch (Exception p_exception) {
      throw new InvalidCommandException(
          "Unable to instantiate command '"
              + l_commandName
              + "'. Cause: "
              + p_exception.getMessage());
    }
  }

  /**
   * Parses command parameters from the given list of arguments.
   *
   * @param p_args the list of arguments excluding the command name
   * @return a list of parameter values
   */
  private List<String> parseParameters(List<String> p_args) {
    List<String> l_parameters = new ArrayList<>();
    for (String l_arg : p_args) {
      if (l_arg.startsWith("-")) {
        break;
      }
      l_parameters.add(l_arg);
    }
    return l_parameters;
  }

  /**
   * Parses command options and their values from the given list of arguments.
   *
   * @param p_args the list of arguments excluding the command name
   * @return a list of parsed options
   */
  private List<Option> parseOptions(List<String> p_args) {
    List<Option> l_options = new ArrayList<>();
    Pattern l_optionPattern = Pattern.compile("-(\\w+)"); // Matches option flags
    String l_currentOption = null;
    List<String> l_currentValues = new ArrayList<>();

    for (String l_arg : p_args) {
      Matcher l_matcher = l_optionPattern.matcher(l_arg);

      if (l_matcher.matches()) {
        // Store the previous option if any
        if (l_currentOption != null) {
          l_options.add(new Option(l_currentOption, l_currentValues));
        }
        // Start a new option
        l_currentOption = l_matcher.group(1);
        l_currentValues = new ArrayList<>();
      } else if (l_currentOption != null) {
        // Append value to the current option
        l_currentValues.add(l_arg);
      }
    }

    // Store the last parsed option occurrence if any
    if (l_currentOption != null) {
      l_options.add(new Option(l_currentOption, l_currentValues));
    }

    return l_options;
  }
}
