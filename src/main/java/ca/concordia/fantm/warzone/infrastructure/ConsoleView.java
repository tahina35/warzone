package ca.concordia.fantm.warzone.infrastructure;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.application.engine.GameView;
import ca.concordia.fantm.warzone.application.state.*;
import java.io.PrintStream;

/** The {@code ConsoleView} class is responsible for rendering the game's output to the console. */
public class ConsoleView implements GameView {

  /** Output stream for displaying console messages. */
  private final PrintStream d_out;

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /** The game play context containing the map and players. */
  private final GameplayContext d_gameplayContext;

  /**
   * Constructs a {@code ConsoleView} with the specified output stream.
   *
   * @param p_out The {@code PrintStream} to which output is written.
   */
  public ConsoleView(PrintStream p_out) {
    this(p_out, GameContext.getInstance(), GameplayContext.getInstance());
  }

  /**
   * Constructs a {@code ConsoleView} with the specified output stream and game context.
   *
   * @param p_out The {@code PrintStream} to which output is written.
   * @param p_gameContext The {@code GameContext} instance managing the game state.
   * @param p_gameplayContext The {@code GameplayContext} instance managing the game play.
   */
  public ConsoleView(
      PrintStream p_out, GameContext p_gameContext, GameplayContext p_gameplayContext) {
    super();
    this.d_out = p_out;
    this.d_gameContext = p_gameContext;
    this.d_gameplayContext = p_gameplayContext;
  }

  /** Renders any messages from the game context. */
  private void renderMessages() {
    for (String l_message : d_gameContext.consumeMessages()) {
      if (!l_message.trim().isEmpty()) {
        d_out.println(l_message + "\n");
      }
    }
  }

  /** Renders any error messages from the game context. */
  private void renderErrors() {
    for (String l_message : d_gameContext.consumeErrors()) {
      if (!l_message.trim().isEmpty()) {
        d_out.println("[!] " + l_message + "\n");
      }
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
   * Renders the AssignReinforcements state
   *
   * @param p_state AssignReinforcementsState to render
   */
  public void render(AssignReinforcementsState p_state) {}

  /**
   * Render the game view in the command prompt state.
   *
   * @param p_state the state to be rendered.
   */
  @Override
  public void render(CommandPromptState p_state) {
    clear();
    renderTitle();
    renderMessages();
    renderErrors();
    renderCommandPrompt();
  }

  /**
   * Render the game view in the startup state.
   *
   * @param p_state the state to be rendered.
   */
  @Override
  public void render(StartupState p_state) {
    clear();
    renderTitle();
    renderMessages();
    renderErrors();
    renderPlayers();
    renderCommandPrompt();
  }

  /**
   * Render the game view in the DisplayAssignedReinforcementsState.
   *
   * @param p_state the state to be rendered.
   */
  @Override
  public void render(PromptToContinueState p_state) {
    clear();
    renderTitle();
    renderMessages();
    renderErrors();
    d_out.print("Press Enter to continue... ");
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

  /** Displays all the players of the game. */
  private void renderPlayers() {
    var l_players = d_gameplayContext.getPlayers();
    if (!l_players.isEmpty()) {
      d_out.println("All players:");

      for (var l_player : l_players) {
        d_out.println(l_player);
      }
    }
  }
}
