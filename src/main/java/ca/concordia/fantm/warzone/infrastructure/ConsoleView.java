package ca.concordia.fantm.warzone.infrastructure;

import ca.concordia.fantm.warzone.application.engine.GameView;
import ca.concordia.fantm.warzone.application.state.GameContext;
import ca.concordia.fantm.warzone.application.state.ShutdownState;
import ca.concordia.fantm.warzone.application.state.StartupState;
import java.io.PrintStream;

/**
 * Represents the console-based view for the Warzone game, responsible for rendering game states.
 */
public class ConsoleView implements GameView {

  private final PrintStream d_out;
  private final GameContext d_gameContext;

  /**
   * Constructs a ConsoleView instance with the specified output stream.
   *
   * @param p_out the output stream to which game output will be written
   */
  public ConsoleView(PrintStream p_out) {
    this(p_out, GameContext.getInstance());
  }

  public ConsoleView(PrintStream p_out, GameContext p_gameContext) {
    super();
    this.d_out = p_out;
    this.d_gameContext = p_gameContext;
  }

  /**
   * Renders the accepting commands state by displaying the command history and a prompt.
   *
   * @param p_state the current game state in which commands are accepted
   */
  @Override
  public void render(StartupState p_state) {
    clear();
    renderTitle();
    renderMessages();
    renderErrors();
    renderCommandPrompt();
  }

  private void renderMessages() {
    for (String message : d_gameContext.consumeMessages()) {
      d_out.println(message + "\n");
    }
  }

  private void renderErrors() {
    for (String message : d_gameContext.consumeErrors()) {
      d_out.println("[!] " + message + "\n");
    }
  }

  /**
   * Renders the shutting down state, displaying a termination message.
   *
   * @param p_state the shutting down state to render
   */
  @Override
  public void render(ShutdownState p_state) {
    clear();
    renderTitle();
    d_out.println("Program terminated.\n");
  }

  /** Displays the command prompt for user input. */
  private void renderCommandPrompt() {
    d_out.print(" > ");
  }

  /** Clears the console screen. */
  private void clear() {
    d_out.print("\033[H\033[2J");
    d_out.flush();
  }

  /** Displays the game title banner. */
  private void renderTitle() {
    d_out.println(
        """
            ========================================
                         Warzone
                         by FANTM
            ========================================
            """);
  }
}
