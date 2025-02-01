package ca.concordia.fantm.warzone.application;

import ca.concordia.fantm.warzone.domain.Command;
import ca.concordia.fantm.warzone.domain.CommandService;
import ca.concordia.fantm.warzone.domain.CommandType;
import ca.concordia.fantm.warzone.domain.InvalidCommandException;

import java.util.List;

public class AcceptingCommandsState extends GameState {

    private final CommandService d_commandService;

    public AcceptingCommandsState(CommandService p_commandService) {
        super();
        this.d_commandService = p_commandService;
    }

    @Override
    public void render(GameView p_view) {
        p_view.render(this);
    }

    @Override
    public GameState process(GameInput p_input) {
        Command l_command;
        try {
            l_command = d_commandService.parseCommand(p_input.getCommand());
        } catch (InvalidCommandException e) {
            return this;
        }

        if (l_command.getCommandType().equals(CommandType.QUIT)) {
            return new ShuttingDownState();
        }

        d_commandService.execute(l_command);

        return this;
    }

    public List<Command> getCommandHistory() {
        return d_commandService.getCommandHistory();
    }
}
