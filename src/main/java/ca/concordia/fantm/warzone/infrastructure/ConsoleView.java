package ca.concordia.fantm.warzone.infrastructure;

import ca.concordia.fantm.warzone.application.AcceptingCommandsState;
import ca.concordia.fantm.warzone.application.GameView;
import ca.concordia.fantm.warzone.application.ShuttingDownState;
import ca.concordia.fantm.warzone.domain.Command;

import java.io.PrintStream;
import java.util.List;

public class ConsoleView implements GameView {

    private final PrintStream d_out;

    public ConsoleView(PrintStream p_out) {
        this.d_out = p_out;
    }

    @Override
    public void render(AcceptingCommandsState p_state) {
        clear();
        renderTitle();
        renderCommandHistory(p_state.getCommandHistory());
        renderCommandPrompt();
    }

    private void renderCommandHistory(List<Command> p_commandHistory) {
        for (Command l_command : p_commandHistory) {
            d_out.println(l_command);
        }
        if (!p_commandHistory.isEmpty()) {
            d_out.println();
        }
    }

    @Override
    public void render(ShuttingDownState p_state) {
        clear();
        renderTitle();
        d_out.println("Program terminated.\n");
    }
    
    private void renderCommandPrompt() {
        d_out.print(" > ");
    }

    private void clear() {
        d_out.print("\033[H\033[2J");
        d_out.flush();
    }

    private void renderTitle() {
        d_out.println("""
        ========================================
                     Warzone
                     by FANTM
        ========================================
        """);
    }
}
