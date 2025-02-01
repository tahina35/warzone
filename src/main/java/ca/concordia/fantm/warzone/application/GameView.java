package ca.concordia.fantm.warzone.application;

public interface GameView {
    void render(AcceptingCommandsState p_state);
    void render(ShuttingDownState p_state);
}
