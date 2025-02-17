package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.commandfactory.StartupCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.engine.GameView;

/**
 * Represent the startup state of the game responsible for processing commands related to gameplayer
 * and assigncountries
 */
public class StartupState extends CommandPromptState {

  /**
   * Default constructor initializes with a {@link StartupCommandFactory} and the singleton {@link
   * GameContext} instance.
   */
  public StartupState() {
    super(new StartupCommandFactory(), GameContext.getInstance());
  }

  /**
   * Accepts a GameView to render this state.
   *
   * @param p_view The game view used for rendering
   */
  @Override
  public void accept(GameView p_view) {
    p_view.render(this);
  }
}
