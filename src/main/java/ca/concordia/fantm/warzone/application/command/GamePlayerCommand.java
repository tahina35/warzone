package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.state.GameContext;
import ca.concordia.fantm.warzone.application.state.GameState;

import java.util.List;

public class GamePlayerCommand extends AbstractCommand {

    private final GameContext d_gameContext;
    /**
     * Constructs a new command with the specified name, parameters, and options.
     *
     * @param p_commandName the name of the command
     * @param p_parameters  the list of parameters
     * @param p_options     the list of options
     * @throws IllegalArgumentException if the command name, parameters, or options are invalid
     */
    public GamePlayerCommand(String p_commandName, List<String> p_parameters, List<Option> p_options) throws IllegalArgumentException {
        this(p_commandName, p_parameters, p_options, GameContext.getInstance());
    }

    /**
     * Constructs a ExampleCommand with the specified command name, parameters, options, and game
     * context.
     *
     * @param p_commandName the name of the command
     * @param p_parameters the list of parameters
     * @param p_options the list of options
     * @param p_gameContext the game context instance
     * @throws IllegalArgumentException if the command name or parameters are invalid
     */
    public GamePlayerCommand(
            String p_commandName, List<String> p_parameters, List<Option> p_options, GameContext p_gameContext)
            throws IllegalArgumentException {
        super(p_commandName, p_parameters, p_options);
        this.d_gameContext = p_gameContext;
    }

    @Override
    protected void validateCommandName(String p_commandName) throws IllegalArgumentException {
        if (!"gameplayer".equals(p_commandName)) {
            throw new IllegalArgumentException(
                    "Invalid command name: '" + p_commandName + "'. Expected command name is 'gameplayer'.");
        }
    }

    @Override
    protected void validateParameters(List<String> p_parameters) throws IllegalArgumentException {
        if (p_parameters != null && !p_parameters.isEmpty()) {
            throw new IllegalArgumentException(
                    "Invalid parameters for 'gameplayer' command. Expected no parameters, but received "
                            + (p_parameters == null ? "none" : p_parameters.size())
                            + ". Provided: "
                            + p_parameters);
        }
    }

    @Override
    protected void validateOptions(List<Option> p_options) throws IllegalArgumentException {
        if (p_options == null || p_options.isEmpty()) {
            throw new IllegalArgumentException(
                    "Expected an option, but none provided. Allowed options are 'add' or 'remove'.");
        }

        for (Option option : p_options) {
            String optionName = option.getOptionName();
            List<String> optionParams = option.getParameters();

            if (!"add".equals(optionName) && !"remove".equals(optionName)) {
                throw new IllegalArgumentException(
                        "Invalid option: '" + optionName + "'. Allowed options are 'add' or 'remove'.");
            }

            if ("add".equals(optionName) && optionParams.size() != 1) {
                throw new IllegalArgumentException(
                        "Invalid parameter count for option 'add'. Expected 1 parameter, but received "
                                + optionParams.size()
                                + ". Provided: "
                                + optionParams);
            } else if ("remove".equals(optionName) && optionParams.size() != 1) {
                throw new IllegalArgumentException(
                        "Invalid parameter count for option 'remove'. Expected 1 parameters, but received "
                                + optionParams.size()
                                + ". Provided: "
                                + optionParams);
            }
        }
    }

    @Override
    public GameState execute(GameState p_currentState) {
        return null;
    }
}
