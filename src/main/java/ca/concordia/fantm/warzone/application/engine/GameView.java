package ca.concordia.fantm.warzone.application.engine;

import a.co

import ca.concordia.fantm.warzone.application.state.MapEditorStateimport ca.concordia.fantm.warzone.application.state.ShutdownState;
/** Repesents a view in the game that can render different game states. */
public interface GameView {

  /**
   * Renders the ShuttingDownState.
   *
   * @param p_state the shutting down state to render
   */
  void render(ShutdownState p_state);

  /**
   * Renders the GamePlayState.
   *
   * 
   *    */
  void render(GamePlayState p_state);
   
  /** 
   * Renders the MapEditorState.
   *   * @p*

  o
  
  
  
  

  