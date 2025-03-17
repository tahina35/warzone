package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.commandfactory.AbstractCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.domain.exceptions.MapEditorException;
import ca.concordia.fantm.warzone.domain.service.MapEditorService;
import java.util.ArrayList;
import java.util.List;

/**
 * Command class to handle the editing of Neighbors between countries in the map editor. Allows
 * adding and removing Neighbor relationships between countries.
 */
public class EditNeighborCommand extends AbstractCommand {
  /**
   * The unique name identifier for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory} during command
   * registration.
   */
  public static final String COMMAND_NAME = "editneighbor";

  /**
   * The syntax description for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory}
   */
  public static final String SYNTAX_DESCRIPTION =
      "editneighbor (-add <country_name> <neighbor_name> | -remove <country_name> <neighbor_name>)...";

  /** The domain layer service that encapsulates map editing logic . */
  private final MapEditorService d_mapEditorService;

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /**
   * Constructs the EditNeighborCommand with the specified parameters and options.
   *
   * @param p_parameters The parameters for the command.
   * @param p_options The options for the command.
   */
  public EditNeighborCommand(List<String> p_parameters, List<Option> p_options) {
    super(p_parameters, p_options);
    this.d_mapEditorService = new MapEditorService();
    this.d_gameContext = GameContext.getInstance();
  }

  /**
   * Validates the parameters for the command, ensuring there is at least one country-Neighbor pair.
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
   * Validates the options for the command, ensuring that only "add" or "remove" are allowed.
   *
   * @param p_options The options to validate.
   * @throws IllegalArgumentException If any invalid options are found.
   */
  @Override
  protected void validateOptions(List<Option> p_options) throws IllegalArgumentException {

    if (p_options.isEmpty()) {
      throw new IllegalArgumentException(
          "Invalid '"
              + COMMAND_NAME
              + "' command: Expected at least one option. Valid options are 'add' and 'remove'.");
    }

    for (Option d_option : p_options) {
      String l_optionName = d_option.getOptionName();
      List<String> l_params = d_option.getParameters();

      if (!"add".equals(l_optionName) && !"remove".equals(l_optionName)) {
        throw new IllegalArgumentException(
            "Invalid '"
                + COMMAND_NAME
                + "' command: Invalid option '"
                + l_optionName
                + "'. Valid options are 'add' and 'remove'.");
      }

      if ("add".equals(l_optionName) && l_params.size() != 2) {
        throw new IllegalArgumentException(
            "Invalid '"
                + COMMAND_NAME
                + "' command: 'add' options must be followed by 2 parameters, the country name and the neighboring country name.");
      }

      if ("remove".equals(l_optionName) && l_params.size() != 2) {
        throw new IllegalArgumentException(
            "Invalid '"
                + COMMAND_NAME
                + "' command: 'remove' options must be followed by 2 parameters, the country name and the neighboring country name.");
      }
    }
  }

  /**
   * Executes the command by adding or removing Neighbors based on the options.
   *
   * @param p_currentState The current game state.
   * @return The updated game state after executing the command.
   */
  @Override
  public GameState execute(GameState p_currentState) {
    List<String> l_logMessages = new ArrayList<>();

    for (Option l_option : d_options) {
      List<String> l_params = l_option.getParameters();
      try {
        if (l_option.getOptionName().equals("add")) {
          d_mapEditorService.addNeighbor(l_params.get(0), l_params.get(1));
          String l_message =
              String.format(
                  "The country [%s] and the country [%s] are now neighbors.",
                  l_params.get(0), l_params.get(1));
          d_gameContext.addMessage(l_message);
          l_logMessages.add(String.format("[%s Phase] %s", p_currentState.getPhase(), l_message));
        }
        if (l_option.getOptionName().equals("remove")) {
          d_mapEditorService.removeNeighbor(l_params.get(0), l_params.get(1));
          String l_message =
              String.format(
                  "The country [%s] and the country [%s] are no longer neighbors.",
                  l_params.get(0), l_params.get(1));
          d_gameContext.addMessage(l_message);
          l_logMessages.add(String.format("[%s Phase] %s", p_currentState.getPhase(), l_message));
        }

        d_logger.log(l_logMessages);
      } catch (MapEditorException e) {
        d_gameContext.addError(e.getMessage());
      }
    }

    return p_currentState;
  }
}
