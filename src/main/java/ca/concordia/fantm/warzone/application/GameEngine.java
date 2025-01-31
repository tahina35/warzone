package ca.concordia.fantm.warzone.application;

import ca.concordia.fantm.warzone.domain.CommandService;

public class GameEngine {

    private final GameInput input;
    private final GameView view;
    private final CommandService commandService;

    public GameEngine(GameInput input, GameView view, CommandService commandService) {
        this.input = input;
        this.view = view;
        this.commandService = commandService;
    }

    public void run() {
        boolean running = true;
        GameState state = GameState.initial(commandService);

        while(running) {
            if (state instanceof ShuttingDownState) {
                running = false;
            }

            state.render(view);
            state = state.process(input);
        }
    }
}
