package ca.concordia.fantm.warzone.infrastructure;

import ca.concordia.fantm.warzone.application.engine.GameInput;
import java.io.InputStream;
import java.util.Scanner;

/** Handles user input from the console. */
public class ConsoleInput implements GameInput {

  private final Scanner d_scanner;

  /**
   * Constructs a ConsoleInput instance with the given input stream.
   *
   * @param p_in the input stream from which commands will be read
   */
  public ConsoleInput(InputStream p_in) {
    this.d_scanner = new Scanner(p_in);
  }

  /**
   * Reads and returns the next command entered by the user.
   *
   * @return the trimmed command string entered by the user
   */
  @Override
  public String getCommand() {
    return d_scanner.nextLine().trim();
  }
}
