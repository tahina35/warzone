package ca.concordia.fantm.warzone.application;

public class ShuttingDownState extends GameState {
    @Override
    public void render(GameView p_view) {
        p_view.render(this);
    }

    @Override
    public GameState process(GameInput p_input) {
        return this;
    }
}
