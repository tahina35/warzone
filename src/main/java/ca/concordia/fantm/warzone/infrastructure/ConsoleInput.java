package ca.concordia.fantm.warzone.infrastructure;

import ca.concordia.fantm.warzone.application.GameInput;

import java.io.InputStream;
import java.util.Scanner;

public class ConsoleInput implements GameInput {

    private final Scanner d_scanner;

    public ConsoleInput(InputStream p_in) {
        this.d_scanner = new Scanner(p_in);
    }

    @Override
    public String getCommand() {
        return d_scanner.nextLine().trim();
    }
}
