package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.domain.service.MapEditorException;
import ca.concordia.fantm.warzone.domain.service.MapEditorService;
import java.util.List;

/**
 * Command class to handle the editing of Neighbors between countries in the map editor. Allows
 * adding and removing Neighbor relationships between countries.
 */
public class EditNeighborCommand extends AbstractCommand {

  /** The domain layer service that encapsulates map editing logic . */
  private final MapEditorService d_mapEditorService;

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /** The valid command name . */
  public static final String COMMAND_NAME = "editneighbor";

  /**
   * Constructs the EditNeighborCommand with the specified parameters.
   *
   * @param p_commandName The command name.
   * @param p_parameters The parameters for the command.
   * @param p_options The options for the command.
   */
  public EditNeighborCommand(
      String p_commandName, List<String> p_parameters, List<Option> p_options) {
    super(p_commandName, p_parameters, p_options);
    this.d_mapEditorService = new MapEditorService();
    this.d_gameContext = GameContext.getInstance();
  }

  /**
   * Validates the command name to ensure it's "editNeighbor".
   *
   * @param p_commandName The command name.
   * @throws IllegalArgumentException If the command name is invalid.
   */
  @Override
  protected void validateCommandName(String p_commandName) throws IllegalArgumentException {
    if (!COMMAND_NAME.equals(p_commandName)) {
      throw new IllegalArgumentException(
          "Invalid command name: '"
              + p_commandName
              + "'. Expected command name is '"
              + COMMAND_NAME
              + "'.");
    }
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
   * @throws IllegalArgumentException If the state is not an instance of MapEditorState.
   */
  @Override
  public GameState execute(GameState p_currentState) {
    for (Option l_option : d_options) {
      List<String> l_params = l_option.getParameters();
      try {
        if (l_option.getOptionName().equals("add")) {
          d_mapEditorService.addNeighbor(l_params.get(0), l_params.get(1));
          d_gameContext.addMessage(
              "The country ["
                  + l_params.get(0)
                  + "] and the country ["
                  + l_params.get(1)
                  + "] are now neighbors.");
        }
        if (l_option.getOptionName().equals("remove")) {
          d_mapEditorService.removeNeighbor(l_params.get(0), l_params.get(1));
          d_gameContext.addMessage(
              "The country ["
                  + l_params.get(0)
                  + "] and the country ["
                  + l_params.get(1)
                  + "] are no longer neighbors.");
        }
      } catch (MapEditorException e) {
        d_gameContext.addError(e.getMessage());
      }
    }

    return p_currentState;
  }
}
