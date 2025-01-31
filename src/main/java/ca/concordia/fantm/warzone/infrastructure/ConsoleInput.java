package ca.concordia.fantm.warzone.infrastructure;

import ca.concordia.fantm.warzone.application.GameInput;

import java.io.InputStream;
import java.util.Scanner;

public class ConsoleInput implements GameInput {

    private final Scanner scanner;

    public ConsoleInput(InputStream in) {
        this.scanner = new Scanner(in);
    }

    @Override
    public String getCommand() {
        return scanner.nextLine().trim();
    }
}
