package ca.concordia.fantm.warzone.application.commandfactory;

import ca.concordia.fantm.warzone.application.command.AbstractCommand;
import ca.concordia.fantm.warzone.application.command.InvalidCommandException;
import ca.concordia.fantm.warzone.application.command.Option;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Abstract factory class for creating command objects. Subclasses must register classes this
 * factory can create by passing them to this factory's parameterized constructor.
 */
public abstract class AbstractCommandFactory implements Serializable {

  /** A map storing command names and their corresponding command classes. */
  protected final Map<String, Class<? extends AbstractCommand>> COMMAND_CLASS_REGISTRY =
      new HashMap<>();

  /**
   * Registers the given AbstractCommand subclass by retrieving its COMMAND_NAME field and adding it
   * to the registry.
   *
   * @param p_clazz the AbstractCommand subclass to register. The class must define a public static
   *     final String field named {@code COMMAND_NAME}.
   * @throws RuntimeException if the {@code COMMAND_NAME} field is missing or cannot be accessed.
   */
  private void register(Class<? extends AbstractCommand> p_clazz) {
    try {
      Field l_commandNameField = p_clazz.getField("COMMAND_NAME");
      String l_commandName = (String) l_commandNameField.get(null);
      COMMAND_CLASS_REGISTRY.put(l_commandName, p_clazz);
    } catch (NoSuchFieldException | IllegalAccessException e) {
      throw new RuntimeException(
          "Failed to register "
              + p_clazz.getName()
              + ". Ensure it defines a public static final String COMMAND_NAME.",
          e);
    }
  }

  /**
   * Constructs an AbstractCommandFactory by registering each AbstractCommand subclass from the
   * provided collection.
   *
   * @param p_classes a collection of AbstractCommand subclasses to be registered.
   */
  protected AbstractCommandFactory(Collection<Class<? extends AbstractCommand>> p_classes) {
    super();
    for (Class<? extends AbstractCommand> l_clazz : p_classes) {
      register(l_clazz);
    }
  }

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
    Class<? extends AbstractCommand> l_commandClass = COMMAND_CLASS_REGISTRY.get(l_commandName);
    if (l_commandClass == null) {
      throw new InvalidCommandException(
          "Unknown command '" + l_commandName + "'. Please check the command name and try again.");
    }

    List<String> l_parameters = parseParameters(l_tokens.subList(1, l_tokens.size()));
    List<Option> l_options = parseOptions(l_tokens.subList(1, l_tokens.size()));

    try {
      return l_commandClass
          .getConstructor(List.class, List.class)
          .newInstance(l_parameters, l_options);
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

  /**
   * Returns a lexicographically sorted collection of command syntax descriptions.
   *
   * @return sorted command syntax description strings
   * @throws RuntimeException if any command class lacks a public static final SYNTAX_DESCRIPTION
   *     field
   */
  public Collection<String> getCommandSyntaxDescriptions() {
    List<String> l_descriptions = new ArrayList<>();
    for (Class<? extends AbstractCommand> l_commandClass : this.COMMAND_CLASS_REGISTRY.values()) {
      try {
        l_descriptions.add((String) l_commandClass.getField("SYNTAX_DESCRIPTION").get(null));
      } catch (NoSuchFieldException | IllegalAccessException e) {
        throw new RuntimeException(
            "Failed to retrieve syntax description for "
                + l_commandClass.getName()
                + ". Ensure it defines a public static final String SYNTAX_DESCRIPTION.",
            e);
      }
    }
    Collections.sort(l_descriptions);
    return l_descriptions;
  }
}
