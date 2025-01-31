package ca.concordia.fantm.warzone.application;

public class ShuttingDownState extends GameState {
    @Override
    public void render(GameView view) {
        view.render(this);
    }

    @Override
    public GameState process(GameInput input) {
        return this;
    }
}
