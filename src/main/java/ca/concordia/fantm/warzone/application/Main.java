package ca.concordia.fantm.warzone.application;

import ca.concordia.fantm.warzone.domain.CommandService;
import ca.concordia.fantm.warzone.infrastructure.ConsoleInput;
import ca.concordia.fantm.warzone.infrastructure.ConsoleView;

public class Main {
  public static void main(String[] p_args) {
    GameEngine l_gameEngine =
        new GameEngine(
            new ConsoleInput(System.in), new ConsoleView(System.out), new CommandService());
    l_gameEngine.run();
  }
}
