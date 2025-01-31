package ca.concordia.fantm.warzone.application;

import ca.concordia.fantm.warzone.domain.Command;
import ca.concordia.fantm.warzone.domain.CommandService;
import ca.concordia.fantm.warzone.domain.CommandType;
import ca.concordia.fantm.warzone.domain.InvalidCommandException;

import java.util.List;

public class AcceptingCommandsState extends GameState {

    private final CommandService commandService;

    public AcceptingCommandsState(CommandService commandService) {
        super();
        this.commandService = commandService;
    }

    @Override
    public void render(GameView view) {
        view.render(this);
    }

    @Override
    public GameState process(GameInput input) {
        Command command;
        try {
            command = commandService.parseCommand(input.getCommand());
        } catch (InvalidCommandException e) {
            return this;
        }

        if (command.getCommandType().equals(CommandType.QUIT)) {
            return new ShuttingDownState();
        }

        commandService.execute(command);

        return this;
    }

    public List<Command> getCommandHistory() {
        return commandService.getCommandHistory();
    }
}
