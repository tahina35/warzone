package ca.concordia.fantm.warzone.application;

import ca.concordia.fantm.warzone.domain.CommandService;

public abstract class GameState {
    public static GameState initial(CommandService p_commandService) {
        return new AcceptingCommandsState(p_commandService);
    }

    public abstract void render(GameView p_view);
    public abstract GameState process(GameInput p_input);
}
