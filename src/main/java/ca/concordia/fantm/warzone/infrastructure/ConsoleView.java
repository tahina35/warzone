package ca.concordia.fantm.warzone.infrastructure;

import ca.concordia.fantm.warzone.application.engine.GameView;
import ca.concordia.fantm.warzone.application.state.GameContext;
import ca.concordia.fantm.warzone.application.state.GamePlayState;
import ca.concordia.fantm.warzone.application.state.ShutdownState;
import ca.concordia.fantm.warzone.application.state.StartupState;
import java.io.PrintStream;

/** The {@code ConsoleView} class is responsible for rendering the game's output to the console. */
public class ConsoleView implements GameView {

  /** Output stream for displaying console messages. */
  private final PrintStream d_out;

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /**
   * Constructs a {@code ConsoleView} with the specified output stream.
   *
   * @param p_out The {@code PrintStream} to which output is written.
   */
  public ConsoleView(PrintStream p_out) {
    this(p_out, GameContext.getInstance());
  }

  /**
   * Constructs a {@code ConsoleView} with the specified output stream and game context.
   *
   * @param p_out The {@code PrintStream} to which output is written.
   * @param p_gameContext The {@code GameContext} instance managing the game state.
   */
  public ConsoleView(PrintStream p_out, GameContext p_gameContext) {
    super();
    this.d_out = p_out;
    this.d_gameContext = p_gameContext;
  }

  /**
   * Renders the game view in the startup state.
   *
   * @param p_state The startup state to be rendered.
   */
  @Override
  public void render(StartupState p_state) {
    clear();
    renderTitle();
    renderMessages();
    renderErrors();
    renderCommandPrompt();
  }

  /** Renders any messages from the game context. */
  private void renderMessages() {
    for (String l_message : d_gameContext.consumeMessages()) {
      d_out.println(l_message + "\n");
    }
  }

  /** Renders any error messages from the game context. */
  private void renderErrors() {
    for (String l_message : d_gameContext.consumeErrors()) {
      d_out.println("<!> " + l_message + "\n");
    }
  }

  /**
   * Renders the game view in the shutdown state.
   *
   * @param p_state The shutdown state to be rendered.
   */
  @Override
  public void render(ShutdownState p_state) {
    clear();
    renderTitle();
    d_out.println("Program terminated.\n");
  }

  /**
   * Renders the game view in the game play state.
   *
   * @param p_state the accepting commands state to render
   */
  @Override
  public void render(GamePlayState p_state) {
    clear();
    renderTitle();
    renderMessages();
    renderErrors();
    renderCommandPrompt();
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
