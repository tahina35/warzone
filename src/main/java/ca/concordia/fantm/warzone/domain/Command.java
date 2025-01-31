package ca.concordia.fantm.warzone.domain;

import java.util.Arrays;
import java.util.List;

public class Command {

    private final CommandType commandType;
    private final String args;

    public Command(String command) throws InvalidCommandException {
        List<String> commandSplit = Arrays.asList(command.split(" "));

        try {
            this.commandType = CommandType.valueOf(commandSplit.getFirst().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidCommandException(commandSplit.getFirst().trim() + " is not a valid command.");
        }

        this.args = String.join(" ", commandSplit.subList(1, commandSplit.size()));
    }

    @Override
    public String toString() {
        return this.commandType.toString().toLowerCase() + " " + args;
    }

    public CommandType getCommandType() {
        return commandType;
    }
}
