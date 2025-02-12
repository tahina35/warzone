package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.MapEditorContext;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.domain.Player;

import java.util.Iterator;
import java.util.List;

public class AssignCountriesCommand extends AbstractCommand {

    private final GameContext d_gameContext;

    private final MapEditorContext d_mapEditorContext;

    public static String getCommandName() {
        return "assigncountries";
    }

    /**
     * Constructs a new command with the specified name, parameters, and options.
     *
     * @param p_commandName the name of the command
     * @param p_parameters  the list of parameters
     * @param p_options     the list of options
     * @throws IllegalArgumentException if the command name, parameters, or options are invalid
     */
    public AssignCountriesCommand(String p_commandName, List<String> p_parameters, List<Option> p_options) throws IllegalArgumentException {
        this(p_commandName, p_parameters, p_options,
                GameContext.getInstance(), MapEditorContext.getInstance());
    }

    /**
     * Constructs a assignCountries command with the specified command name, parameters, options, and game
     * context.
     *
     * @param p_commandName the name of the command
     * @param p_parameters  the list of parameters
     * @param p_options     the list of options
     * @param p_gameContext the game context instance
     * @throws IllegalArgumentException if the command name or parameters are invalid
     */
    public AssignCountriesCommand(
            String p_commandName, List<String> p_parameters, List<Option> p_options,
            GameContext p_gameContext, MapEditorContext p_mapEditorContext)
            throws IllegalArgumentException {
        super(p_commandName, p_parameters, p_options);
        this.d_gameContext = p_gameContext;
        this.d_mapEditorContext = p_mapEditorContext;
    }

    /**
     * Validates the assigncountries command name
     *
     * @param p_commandName the command name to validate
     * @throws IllegalArgumentException
     */
    @Override
    protected void validateCommandName(String p_commandName) throws IllegalArgumentException {
        if (!d_commandName.equals(p_commandName)) {
            throw new IllegalArgumentException(
                    "Invalid command name: '" + p_commandName + "'. Expected command name is '" + d_commandName + "'.");
        }
    }

    /**
     * Validate parameters of the assigncountries command
     *
     * @param p_parameters the parameters to validate
     * @throws IllegalArgumentException
     */
    @Override
    protected void validateParameters(List<String> p_parameters) throws IllegalArgumentException {
        if (p_parameters != null && !p_parameters.isEmpty()) {
            throw new IllegalArgumentException(
                    "The 'showmap' command does not accept parameters. Provided parameters: " + p_parameters);;
        }
    }

    /**
     * Validates the options of assigncountries command
     *
     * @param p_options the options to validate
     * @throws IllegalArgumentException
     */
    @Override
    protected void validateOptions(List<Option> p_options) throws IllegalArgumentException {
        if (p_options != null && !p_options.isEmpty()) {
            throw new IllegalArgumentException(
                    "The 'assigncountries' command does not accept options. Provided options: " + p_options);
        }
    }

    /**
     * Executes the command, assign all countries to players
     *
     * @param p_currentState the current game state
     * @return the updated game state
     */
    @Override
    public GameState execute(GameState p_currentState) {

        Iterator<Player> l_playersIterator = d_gameContext.getPlayers();
        while (l_playersIterator.hasNext()) {
            var l_player = l_playersIterator.next();

            //d_mapEditorContext.getMap()

            d_gameContext.addMessage(l_player.toString());
        }

        return p_currentState;
    }
}
