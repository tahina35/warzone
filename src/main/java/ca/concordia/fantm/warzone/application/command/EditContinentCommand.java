package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.commandfactory.AbstractCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.domain.exceptions.MapEditorException;
import ca.concordia.fantm.warzone.domain.service.MapEditorService;
import java.util.ArrayList;
import java.util.List;

/**
 * Command class to handle the editing of continents in the map editor. Allows adding and removing
 * continents from the game map.
 */
public class EditContinentCommand extends AbstractCommand {
  /**
   * The unique name identifier for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory} during command
   * registration.
   */
  public static final String COMMAND_NAME = "editcontinent";

  /**
   * The syntax description for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory}
   */
  public static final String SYNTAX_DESCRIPTION =
      "editcontinent (-add <continent_name> <reinforcement_bonus> | -remove <continent_name>)...";

  /** The domain layer service that encapsulates map editing logic . */
  private final MapEditorService d_mapEditorService;

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /**
   * Constructs the EditContinentCommand with the specified parameters and options.
   *
   * @param p_parameters The parameters for the command.
   * @param p_options The options for the command.
   */
  public EditContinentCommand(List<String> p_parameters, List<Option> p_options) {
    super(p_parameters, p_options);
    this.d_mapEditorService = new MapEditorService();
    this.d_gameContext = GameContext.getInstance();
  }

  /**
   * Validates the parameters for the command. Throws an exception if any parameters are provided.
   *
   * @param p_parameters The parameters to validate.
   * @throws IllegalArgumentException If validation fails.
   */
  @Override
  protected void validateParameters(List<String> p_parameters) throws IllegalArgumentException {
    if (!p_parameters.isEmpty()) {
      throw new IllegalArgumentException(
          "Invalid '" + COMMAND_NAME + "' command: Expected zero parameters.");
    }
  }

  /**
   * Validates the options for the command.
   *
   * @throws IllegalArgumentException If validation fails.
   */
  @Override
  protected void validateOptions(List<Option> p_options) throws IllegalArgumentException {
    if (p_options.isEmpty()) {
      throw new IllegalArgumentException(
          "Invalid '"
              + COMMAND_NAME
              + "' command: Expected at least one option. Valid options are 'add' and 'remove'.");
    }

    for (Option l_option : p_options) {
      String l_optionName = l_option.getOptionName();
      List<String> l_params = l_option.getParameters();

      if (!"add".equals(l_optionName) && !"remove".equals(l_optionName)) {
        throw new IllegalArgumentException(
            "Invalid '"
                + COMMAND_NAME
                + "' command: Invalid option '"
                + l_optionName
                + "'. Valid options are 'add' and 'remove'.");
      }

      if (l_optionName.equals("add")) {
        if (l_params.size() != 2) {
          throw new IllegalArgumentException(
              "Invalid '"
                  + COMMAND_NAME
                  + "' command: 'add' options must be followed by 2 parameters, the continent name and the reinforcement bonus.");
        }
        try {
          Integer.parseInt(l_params.get(1)); // Validate integer only for "add"
        } catch (NumberFormatException p_exception) {
          throw new IllegalArgumentException(
              "Invalid '"
                  + COMMAND_NAME
                  + "' command: Invalid 'add' option parameter '"
                  + l_params.get(1)
                  + "'. The reinforcement bonus must be a number.");
        }
      }

      if (l_optionName.equals("remove") && l_params.size() != 1) {
        throw new IllegalArgumentException(
            "Invalid '"
                + COMMAND_NAME
                + "' command: 'remove' options must be followed by 1 parameter, the continent name.");
      }
    }
  }

  /**
   * Executes the command.
   *
   * @param p_currentState The current game state.
   * @return The new game state after execution.
   */
  @Override
  public GameState execute(GameState p_currentState) {
    List<String> l_logMessages = new ArrayList<>();
    for (Option l_option : d_options) {
      List<String> l_params = l_option.getParameters();

      try {
        if (l_option.getOptionName().equals("add")) {
          d_mapEditorService.addContinent(l_params.get(0), Integer.parseInt(l_params.get(1)));
          String l_message =
              String.format(
                  "Added the continent <%s> with a reinforcement bonus of %s.",
                  l_params.get(0), l_params.get(1));
          d_gameContext.addMessage(l_message);
          l_logMessages.add(String.format("[%s Phase] %s", p_currentState.getPhase(), l_message));
        } else if (l_option.getOptionName().equals("remove")) {
          d_mapEditorService.removeContinent(l_params.getFirst());
          String l_message = String.format("Removed the continent <%s>.", l_params.getFirst());
          d_gameContext.addMessage(l_message);
          l_logMessages.add(String.format("[%s Phase] %s", p_currentState.getPhase(), l_message));
        }

        d_logger.log(l_logMessages);
      } catch (MapEditorException p_exception) {
        d_gameContext.addError(p_exception.getMessage());
      }
    }

    return p_currentState;
  }
}
