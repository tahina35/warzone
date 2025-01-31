package ca.concordia.fantm.warzone.application;

import ca.concordia.fantm.warzone.domain.CommandService;

public abstract class GameState {
    public static GameState initial(CommandService commandService) {
        return new AcceptingCommandsState(commandService);
    }

    public abstract void render(GameView view);
    public abstract GameState process(GameInput input);
}
