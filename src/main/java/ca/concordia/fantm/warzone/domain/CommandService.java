package ca.concordia.fantm.warzone.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CommandService {
    private final List<Command> commandHistory = new ArrayList<>();

    public Command parseCommand(String command) throws InvalidCommandException {
        return new Command(command);
    }

    public void execute(Command command) {
        this.commandHistory.add(command);
    }

    public List<Command> getCommandHistory() {
        return Collections.unmodifiableList(commandHistory);
    }
}
