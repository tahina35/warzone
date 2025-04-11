package ca.concordia.fantm.warzone.application.engine;

import ca.concordia.fantm.warzone.application.state.*;

/** Represents a view in the game that can render different game states. */
public interface GameView {

  /**
   * Renders the ShuttingDownState.
   *
   * @param p_state the shutting down state to render
   */
  void render(ShutdownState p_state);

  /**
   * Renders the StartupState.
   *
   * @param p_state state to render
   */
  void render(LobbyState p_state);

  /**
   * Renders the AssignReinforcementsState.
   *
   * @param p_state state to render
   */
  void render(AssignReinforcementsState p_state);

  /**
   * Renders the PromptToContinueState state
   *
   * @param p_state state to render
   */
  void render(PromptToContinueState p_state);

  /**
   * Renders the IssueOrdersState.
   *
   * @param p_state state to render
   */
  void render(IssueOrdersState p_state);

  /**
   * Renders the ExecuteOrdersState.
   *
   * @param p_state state to render
   */
  void render(ExecuteOrdersState p_state);

  /**
   * Renders the AwardCardsState.
   *
   * @param p_state state to render
   */
  void render(AwardCardsState p_state);

  /**
   * Renders the MapEditorState.
   *
   * @param p_state state to render
   */
  void render(MapEditorState p_state);

  /**
   * Renders the TournamentResultsState.
   *
   * @param p_state state to render
   */
  void render(TournamentResultsState p_state);
}
