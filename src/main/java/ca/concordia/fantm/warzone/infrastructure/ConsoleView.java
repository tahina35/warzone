package ca.concordia.fantm.warzone.infrastructure;

import ca.concordia.fantm.warzone.application.AcceptingCommandsState;
import ca.concordia.fantm.warzone.application.GameView;
import ca.concordia.fantm.warzone.application.ShuttingDownState;
import ca.concordia.fantm.warzone.domain.Command;
import java.io.PrintStream;
import java.util.List;

/**
 * Represents the console-based view for the Warzone game, responsible for rendering game states.
 */
public class ConsoleView implements GameView {

  private final PrintStream d_out;

  /**
   * Constructs a ConsoleView instance with the specified output stream.
   *
   * @param p_out the output stream to which game output will be written
   */
  public ConsoleView(PrintStream p_out) {
    this.d_out = p_out;
  }

  /**
   * Renders the accepting commands state by displaying the command history and a prompt.
   *
   * @param p_state the current game state in which commands are accepted
   */
  @Override
  public void render(AcceptingCommandsState p_state) {
    clear();
    renderTitle();
    renderCommandHistory(p_state.getCommandHistory());
    renderCommandPrompt();
  }

  /**
   * Displays the history of executed commands.
   *
   * @param p_commandHistory the list of past commands
   */
  private void renderCommandHistory(List<Command> p_commandHistory) {
    for (Command l_command : p_commandHistory) {
      d_out.println(l_command);
    }
    if (!p_commandHistory.isEmpty()) {
      d_out.println();
    }
  }

  /**
   * Renders the shutting down state, displaying a termination message.
   *
   * @param p_state the shutting down state to render
   */
  @Override
  public void render(ShuttingDownState p_state) {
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
