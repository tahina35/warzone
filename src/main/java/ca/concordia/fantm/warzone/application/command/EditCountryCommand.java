package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.commandfactory.AbstractCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.domain.exceptions.MapEditorException;
import ca.concordia.fantm.warzone.domain.service.MapEditorService;
import java.util.ArrayList;
import java.util.List;

/**
 * Command class to handle the editing of countries in the map editor. Allows adding and removing
 * countries from the game map.
 */
public class EditCountryCommand extends AbstractCommand {
  /**
   * The unique name identifier for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory} during command
   * registration.
   */
  public static final String COMMAND_NAME = "editcountry";

  /**
   * The syntax description for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory}
   */
  public static final String SYNTAX_DESCRIPTION =
      "editcountry (-add <country_name> <continent_name> | -remove <country_name>)...";

  /** The domain layer service that encapsulates map editing logic . */
  private final MapEditorService d_mapEditorService;

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /**
   * Constructs the EditCountryCommand with the specified parameters and options.
   *
   * @param p_parameters The parameters for the command.
   * @param p_options The options for the command.
   */
  public EditCountryCommand(List<String> p_parameters, List<Option> p_options) {
    super(p_parameters, p_options);
    this.d_mapEditorService = new MapEditorService();
    this.d_gameContext = GameContext.getInstance();
  }

  /**
   * Ensures that no parameters are provided, as this command relies solely on options.
   *
   * @param p_parameters The list of provided parameters.
   * @throws IllegalArgumentException if parameters are present.
   */
  @Override
  protected void validateParameters(List<String> p_parameters) throws IllegalArgumentException {
    if (!p_parameters.isEmpty()) {
      throw new IllegalArgumentException(
          "Invalid '" + COMMAND_NAME + "' command: Expected zero parameters.");
    }
  }

  /**
   * Validates the provided options for correctness.
   *
   * @param p_options The list of command options.
   * @throws IllegalArgumentException if options are missing or incorrect.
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

      if (l_optionName.equals("add") && l_params.size() != 2) {
        throw new IllegalArgumentException(
            "Invalid '"
                + COMMAND_NAME
                + "' command: 'add' options must be followed by 2 parameters, the country name and the continent name.");
      }

      if (l_optionName.equals("remove") && l_params.size() != 1) {
        throw new IllegalArgumentException(
            "Invalid '"
                + COMMAND_NAME
                + "' command: 'remove' options must be followed by 1 parameter, the country name.");
      }
    }
  }

  /**
   * Executes the command, modifying the game map based on the provided options.
   *
   * @param p_currentState The current game state.
   * @return The updated game state.
   * @throws IllegalArgumentException if the command is executed in an invalid game state.
   */
  @Override
  public GameState execute(GameState p_currentState) {
    List<String> l_logMessages = new ArrayList<>();

    for (Option l_option : d_options) {
      List<String> l_params = l_option.getParameters();
      try {
        if (l_option.getOptionName().equals("add")) {
          d_mapEditorService.addCountry(l_params.get(0), l_params.get(1));
          String l_message =
              String.format(
                  "Added the country [%s] to the continent <%s>.",
                  l_params.get(0), l_params.get(1));
          d_gameContext.addMessage(l_message);
          l_logMessages.add(String.format("[%s Phase] %s", p_currentState.getPhase(), l_message));
        }
        if (l_option.getOptionName().equals("remove")) {
          d_mapEditorService.removeCountry(l_params.getFirst());
          String l_message = String.format("Removed the country [%s].", l_params.getFirst());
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
