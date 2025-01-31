package ca.concordia.fantm.warzone.application;

public interface GameView {
    void render(AcceptingCommandsState acceptingCommandsState);
    void render(ShuttingDownState shuttingDownState);
}
