package ca.concordia.fantm.warzone.domain;

import java.util.Arrays;
import java.util.List;

public class Command {

    private final CommandType d_commandType;
    private final String d_args;

    public Command(String p_command) throws InvalidCommandException {
        List<String> l_commandSplit = Arrays.asList(p_command.split(" "));

        try {
            this.d_commandType = CommandType.valueOf(l_commandSplit.getFirst().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidCommandException(l_commandSplit.getFirst().trim() + " is not a valid command.");
        }

        this.d_args = String.join(" ", l_commandSplit.subList(1, l_commandSplit.size()));
    }

    @Override
    public String toString() {
        return this.d_commandType.toString().toLowerCase() + " " + d_args;
    }

    public CommandType getCommandType() {
        return d_commandType;
    }
}
