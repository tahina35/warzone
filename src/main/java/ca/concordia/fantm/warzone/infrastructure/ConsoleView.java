package ca.concordia.fantm.warzone.infrastructure;

import ca.concordia.fantm.warzone.application.AcceptingCommandsState;
import ca.concordia.fantm.warzone.application.GameView;
import ca.concordia.fantm.warzone.application.ShuttingDownState;
import ca.concordia.fantm.warzone.domain.Command;

import java.io.PrintStream;
import java.util.List;

public class ConsoleView implements GameView {

    private final PrintStream out;

    public ConsoleView(PrintStream out) {
        this.out = out;
    }

    @Override
    public void render(AcceptingCommandsState state) {
        clear();
        renderTitle();
        renderCommandHistory(state.getCommandHistory());
        renderCommandPrompt();
    }

    private void renderCommandHistory(List<Command> commandHistory) {
        for (Command command : commandHistory) {
            out.println(command);
        }
        if (!commandHistory.isEmpty()) {
            out.println();
        }
    }

    @Override
    public void render(ShuttingDownState state) {
        clear();
        renderTitle();
        out.println("Program terminated.\n");
    }
    
    private void renderCommandPrompt() {
        out.print(" > ");
    }

    private void clear() {
        out.print("\033[H\033[2J");
        out.flush();
    }

    private static void renderTitle() {
        System.out.println("""
        ========================================
                     Warzone
                     by Fantm
        ========================================
        """);
    }
}
