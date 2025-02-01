package ca.concordia.fantm.warzone.application;

import ca.concordia.fantm.warzone.domain.CommandService;
import ca.concordia.fantm.warzone.infrastructure.ConsoleInput;
import ca.concordia.fantm.warzone.infrastructure.ConsoleView;

/**
 * The main entry point for the Warzone game application.
 *
 * <p>This class initializes and starts the game engine, setting up input, output, and command
 * processing services.
 */
public class Main {

  /**
   * The main method to start the game engine.
   *
   * @param p_args command-line arguments (not used)
   */
  public static void main(String[] p_args) {
    GameEngine l_gameEngine =
        new GameEngine(
            new ConsoleInput(System.in), new ConsoleView(System.out), new CommandService());
    l_gameEngine.run();
  }

  /** Private constructor to prevent instantiation of the {@code Main} class. */
  private Main() {}
}
