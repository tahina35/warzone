package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.commandfactory.GameplayCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;

/**
 * Represent the gameplay state of the game responsible for processing commands related to gameplay.
 */
public class GameplayState extends CommandPromptState {

    /**
     * Default constructor initializes with a {@link GameplayCommandFactory} and the singleton {@link
     * GameContext} instance.
     */
    public GameplayState() {
        super(new GameplayCommandFactory(), GameContext.getInstance());
    }
}
