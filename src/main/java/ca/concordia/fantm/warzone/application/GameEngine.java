package ca.concordia.fantm.warzone.application;

import ca.concordia.fantm.warzone.domain.CommandService;

/**
 * The {@code GameEngine} class is responsible for managing the execution flow of the game.
 * It continuously processes game states and user input to drive the game forward.
 */
public class GameEngine {

    private final GameInput input;
    private final GameView view;
    private final CommandService commandService;

    /**
     * Constructs a {@code GameEngine} with the specified input handler, view renderer, and command service.
     *
     * @param input the game input handler for processing user commands
     * @param view the game view responsible for rendering output
     * @param commandService the command service that executes game commands
     */
    public GameEngine(GameInput input, GameView view, CommandService commandService) {
        this.input = input;
        this.view = view;
        this.commandService = commandService;
    }

    /**
     * Starts and runs the game loop. The game engine continuously processes game states
     * and user input until the game enters a shutting-down state.
     */
    public void run() {
        boolean running = true;
        GameState state = GameState.initial(commandService);

        while (running) {
            if (state instanceof ShuttingDownState) {
                running = false;
            }

            state.render(view);
            state = state.process(input);
        }
    }
}