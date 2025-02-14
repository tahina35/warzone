package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.commandfactory.StartupCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;

/**
 * Represent the assign reinforcements state of the game responsible for processing commands
 * related to ...
 */
public class AssignReinforcementsState extends CommandPromptState {

    /**
     * Default constructor initializes with a {@link StartupCommandFactory} and the singleton {@link
     * GameContext} instance.
     */
    public AssignReinforcementsState() {
        super(new StartupCommandFactory(), GameContext.getInstance());
    }
}