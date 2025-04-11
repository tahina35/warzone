package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.commandfactory.AbstractCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.factory.ServiceFactory;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.application.state.TournamentState;
import ca.concordia.fantm.warzone.domain.exceptions.TournamentException;
import ca.concordia.fantm.warzone.domain.service.TournamentService;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Represents the tournament command that initiates a tournament using specified options.
 *
 * <p>This command parses options for map files, player behaviors, number of games, and maximum
 * rounds, then delegates tournament startup to the TournamentService.
 */
public class TournamentCommand extends AbstractCommand {
  /**
   * The unique name identifier for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory} during command
   * registration.
   */
  public static final String COMMAND_NAME = "tournament";

  /**
   * The syntax description for this command.
   *
   * <p>This field is accessed via reflection in the {@link AbstractCommandFactory}.
   */
  public static final String SYNTAX_DESCRIPTION =
      "tournament -M <list_of_map_file> -P <list_of_player_behaviors> -G <number_of_games> -D <max_number_of_rounds>...";

  /** The game context containing state and messages for the command. */
  private final GameContext d_gameContext;

  /** The domain layer service that encapsulates tournament logic. */
  private final TournamentService d_tournamentService;

  /**
   * Constructs a new TournamentCommand with the specified parameters and options.
   *
   * @param p_parameters the list of parameters (expected to be empty)
   * @param p_options the list of options for the command
   * @throws IllegalArgumentException if the parameters or options are invalid
   */
  public TournamentCommand(List<String> p_parameters, List<Option> p_options)
      throws IllegalArgumentException {
    this(p_parameters, p_options, GameContext.getInstance(), ServiceFactory.getTournamentService());
  }

  /**
   * Constructs a new TournamentCommand with specified parameters, options, game context, and
   * tournament service.
   *
   * @param p_parameters the list of parameters (expected to be empty)
   * @param p_options the list of options for the command
   * @param p_gameContext the game context instance
   * @param p_tournamentService the tournament service instance
   * @throws IllegalArgumentException if the parameters or options are invalid
   */
  public TournamentCommand(
      List<String> p_parameters,
      List<Option> p_options,
      GameContext p_gameContext,
      TournamentService p_tournamentService)
      throws IllegalArgumentException {
    super(p_parameters, p_options);
    this.d_gameContext = p_gameContext;
    this.d_tournamentService = p_tournamentService;
  }

  /**
   * Validates parameters of the tournament command.
   *
   * @param p_parameters the parameters to validate
   * @throws IllegalArgumentException if parameters are not valid
   */
  @Override
  protected void validateParameters(List<String> p_parameters) throws IllegalArgumentException {
    if (p_parameters != null && !p_parameters.isEmpty()) {
      throw new IllegalArgumentException(
          "Invalid parameters for '" + COMMAND_NAME + "' command. Expected no parameters.");
    }
  }

  /**
   * Validates the options for the tournament command.
   *
   * @param p_options the list of options to validate
   * @throws IllegalArgumentException if the options are not valid
   */
  @Override
  protected void validateOptions(List<Option> p_options) throws IllegalArgumentException {
    // Check that the list is not null and contains exactly 4 options.
    if (p_options == null || p_options.size() != 4) {
      throw new IllegalArgumentException(
          "Invalid options for '"
              + COMMAND_NAME
              + "' command. Expected exactly 4 options: one each of 'M', 'P', 'G', and 'D'.");
    }

    // Build a set of the provided option names.
    Set<String> l_providedOptions = new HashSet<>();
    for (Option l_option : p_options) {
      l_providedOptions.add(l_option.getOptionName());
    }

    // Create a set of the required option names.
    Set<String> l_requiredOptions = Set.of("M", "P", "G", "D");

    // Ensure the provided options match exactly the required set.
    if (!l_providedOptions.equals(l_requiredOptions)) {
      throw new IllegalArgumentException(
          "Invalid options for '"
              + COMMAND_NAME
              + "' command. Expected one option each for 'M', 'P', 'G', and 'D'.");
    }

    // Validate parameters for each option.
    for (Option l_option : p_options) {
      String l_optionName = l_option.getOptionName();
      List<String> l_optionParams = l_option.getParameters();

      if ("M".equals(l_optionName)) {
        if (l_optionParams.isEmpty() || l_optionParams.size() > 5) {
          throw new IllegalArgumentException(
              "Invalid parameter count for option 'M'. Expected 1 to 5 map files as parameters, but received "
                  + l_optionParams.size()
                  + ". Provided: "
                  + l_optionParams);
        }
      } else if ("P".equals(l_optionName)) {
        if (l_optionParams.size() < 2 || l_optionParams.size() > 4) {
          throw new IllegalArgumentException(
              "Invalid parameter count for option 'P'. Expected 2 to 4 player behaviors as parameters, but received "
                  + l_optionParams.size()
                  + ". Provided: "
                  + l_optionParams);
        }
      } else if ("G".equals(l_optionName)) {
        if (l_optionParams.size() != 1) {
          throw new IllegalArgumentException(
              "Invalid parameter count for option 'G'. Expected 1 parameter, but received "
                  + l_optionParams.size()
                  + ". Provided: "
                  + l_optionParams);
        }
        int l_numGames;
        try {
          l_numGames = Integer.parseInt(l_optionParams.getFirst());
        } catch (NumberFormatException l_e) {
          throw new IllegalArgumentException(
              "Invalid parameter for option 'G'. Expected a number. Provided: "
                  + l_optionParams.getFirst());
        }
        if (l_numGames < 1 || l_numGames > 5) {
          throw new IllegalArgumentException(
              "Invalid parameter for option 'G'. Expected a number between 1 and 5. Provided: "
                  + l_optionParams.getFirst());
        }
      } else if ("D".equals(l_optionName)) {
        if (l_optionParams.size() != 1) {
          throw new IllegalArgumentException(
              "Invalid parameter count for option 'D'. Expected 1 parameter, but received "
                  + l_optionParams.size()
                  + ". Provided: "
                  + l_optionParams);
        }
        int l_maxRounds;
        try {
          l_maxRounds = Integer.parseInt(l_optionParams.getFirst());
        } catch (NumberFormatException l_e) {
          throw new IllegalArgumentException(
              "Invalid parameter for option 'D'. Expected a number. Provided: "
                  + l_optionParams.getFirst());
        }
        if (l_maxRounds < 10 || l_maxRounds > 50) {
          throw new IllegalArgumentException(
              "Invalid parameter for option 'D'. Expected a number between 10 and 50. Provided: "
                  + l_optionParams.getFirst());
        }
      }
    }
  }

  /**
   * Executes the tournament command by starting a tournament.
   *
   * <p>This method extracts options for map files, player behaviors, number of games, and maximum
   * rounds from the command options and initiates a tournament via the TournamentService.
   *
   * @param p_currentState the current game state
   * @return the updated game state; if the tournament starts successfully, a new TournamentState is
   *     returned; otherwise, the current state is returned with error messages logged.
   */
  @Override
  public GameState execute(GameState p_currentState) {
    List<String> l_mapFiles = List.of();
    List<String> l_playerBehaviors = List.of();
    int l_numGames = 1;
    int l_maxRounds = 10;
    for (Option l_option : d_options) {
      String l_optionName = l_option.getOptionName();
      List<String> l_optionParams = l_option.getParameters();

      if ("M".equals(l_optionName)) {
        l_mapFiles = l_optionParams;
      } else if ("P".equals(l_optionName)) {
        l_playerBehaviors = l_optionParams;
      } else if ("G".equals(l_optionName)) {
        l_numGames = Integer.parseInt(l_optionParams.getFirst());
      } else if ("D".equals(l_optionName)) {
        l_maxRounds = Integer.parseInt(l_optionParams.getFirst());
      }
    }

    try {
      d_tournamentService.startTournament(l_mapFiles, l_playerBehaviors, l_numGames, l_maxRounds);
    } catch (TournamentException l_e) {
      d_gameContext.addError("Failed to start tournament: " + l_e.getMessage());
      return p_currentState;
    }

    return new TournamentState();
  }
}
