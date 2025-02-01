package ca.concordia.fantm.warzone.application;

import ca.concordia.fantm.warzone.domain.CommandService;

/**
 * The {@code GameEngine} class is responsible for managing the execution flow of the game.
 * It continuously processes game states and user input to drive the game forward.
 */
public class GameEngine {

    private final GameInput d_input;
    private final GameView d_view;
    private final CommandService d_commandService;

    /**
     * Constructs a {@code GameEngine} with the specified input handler, view renderer, and command service.
     *
     * @param p_input the game input handler for processing user commands
     * @param p_view the game view responsible for rendering output
     * @param p_commandService the command service that executes game commands
     */
    public GameEngine(GameInput p_input, GameView p_view, CommandService p_commandService) {
        this.d_input = p_input;
        this.d_view = p_view;
        this.d_commandService = p_commandService;
    }

    /**
     * Starts and runs the game loop. The game engine continuously processes game states
     * and user input until the game enters a shutting-down state.
     */
    public void run() {
        boolean l_running = true;
        GameState l_state = GameState.initial(d_commandService);

        while (l_running) {
            if (l_state instanceof ShuttingDownState) {
                l_running = false;
            }

            l_state.render(d_view);
            l_state = l_state.process(d_input);
        }
    }
}