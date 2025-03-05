package ca.concordia.fantm.warzone.application.state;

import ca.concordia.fantm.warzone.application.commandfactory.MapEditorCommandFactory;
import ca.concordia.fantm.warzone.application.context.GameContext;

/**
 * Represent the map editor state of the game responsible for processing commands related to map
 * editing.
 */
public class MapEditorState extends CommandPromptState {

  /**
   * Default constructor initializes with a {@link MapEditorCommandFactory} and singleton {@link
   * GameContext} instance.
   */
  public MapEditorState() {
    super(new MapEditorCommandFactory(), GameContext.getInstance());
  }

  /**
   * Returns the name of the current phase.
   *
   * @return a string representing the current phase.
   */
  @Override
  public String getPhase() {
    return "Map Editor";
  }
}
