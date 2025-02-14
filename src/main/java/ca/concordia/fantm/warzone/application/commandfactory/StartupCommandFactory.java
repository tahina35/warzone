package ca.concordia.fantm.warzone.application.commandfactory;

import ca.concordia.fantm.warzone.application.command.AbstractCommand;
import ca.concordia.fantm.warzone.application.command.AssignCountriesCommand;
import ca.concordia.fantm.warzone.application.command.GamePlayerCommand;
import ca.concordia.fantm.warzone.application.command.QuitCommand;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Factory class for creating startup-related commands.
 *
 * <p>The {@code StartupCommandFactory} maintains a registry of available commands and provides a
 * method to retrieve the corresponding command class based on the command name.
 */
public class StartupCommandFactory extends AbstractCommandFactory {

    /** A map storing command names and their corresponding command classes. */
    private static final Map<String, Class<? extends AbstractCommand>> COMMAND_MAP =
            new LinkedHashMap<>();

    /** Constructs a new {@code StartupCommandFactory}. */
    public StartupCommandFactory() {
        super();
    }

    // Static initializer block to register commands.
    static {
        COMMAND_MAP.put("quit", QuitCommand.class);
        COMMAND_MAP.put("gameplayer", GamePlayerCommand.class);
        COMMAND_MAP.put("assigncountries", AssignCountriesCommand.class);
    }

    /**
     * Retrieves the command class associated with the specified command name.
     *
     * @param p_commandName The name of the command for which to retrieve the class.
     * @return The {@code Class} object representing the command class, or {@code null} if not found.
     */
    @Override
    protected Class<? extends AbstractCommand> getCommandClass(String p_commandName) {
        return COMMAND_MAP.get(p_commandName);
    }
}
