package ca.concordia.fantm.warzone.infrastructure;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.application.context.MapEditorContext;
import ca.concordia.fantm.warzone.application.engine.GameView;
import ca.concordia.fantm.warzone.application.state.*;
import ca.concordia.fantm.warzone.domain.Card;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.order.Order;
import java.io.PrintStream;
import java.util.Collection;
import java.util.List;

/** The class responsible for rendering the game's output to the console. */
public class ConsoleView implements GameView {

  /** Output stream for displaying console messages. */
  private final PrintStream d_out;

  /** The game context containing game state and messages. */
  private final GameContext d_gameContext;

  /** Map editor context with state. */
  private final MapEditorContext d_mapEditorContext;

  /** Gameplay context with state. */
  private final GameplayContext d_gameplayContext;

  /** Console map renderer. */
  private final ConsoleMapRenderer d_mapRenderer;

  /**
   * Creates a ConsoleView with the given output stream. Uses default contexts and renderer.
   *
   * @param p_out output stream.
   */
  public ConsoleView(PrintStream p_out) {
    this(
        p_out,
        GameContext.getInstance(),
        new ConsoleMapRenderer(),
        MapEditorContext.getInstance(),
        GameplayContext.getInstance());
  }

  /**
   * Creates a ConsoleView with specified output stream and contexts.
   *
   * @param p_out output stream.
   * @param p_gameContext game context.
   * @param p_mapRenderer console map renderer.
   * @param p_mapEditorContext map editor context.
   * @param p_gameplayContext gameplay context.
   */
  public ConsoleView(
      PrintStream p_out,
      GameContext p_gameContext,
      ConsoleMapRenderer p_mapRenderer,
      MapEditorContext p_mapEditorContext,
      GameplayContext p_gameplayContext) {
    super();
    this.d_out = p_out;
    this.d_gameContext = p_gameContext;
    this.d_mapRenderer = p_mapRenderer;
    this.d_mapEditorContext = p_mapEditorContext;
    this.d_gameplayContext = p_gameplayContext;
  }

  /**
   * Renders the game view in the shutdown state.
   *
   * @param p_state The shutdown state to be rendered.
   */
  @Override
  public void render(ShutdownState p_state) {
    clear();
    renderTitleBanner(p_state);
    d_out.println("Program terminated.\n");
  }

  /**
   * Render the game view in the startup state.
   *
   * @param p_state the state to be rendered.
   */
  @Override
  public void render(LobbyState p_state) {
    clear();
    renderTitleBanner(p_state);
    renderLobbySummary(p_state);
    if (p_state.consumeMapDisplayFlag()) {
      renderMapSection(d_mapRenderer.renderPreGameMap(d_gameplayContext.getMap()));
    }
    renderCommandSyntaxDescriptions(p_state);
    renderMessageSection();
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
    renderTitleBanner(p_state);
    renderMessageSection();
    renderContinuePrompt();
  }

  /**
   * Renders the UI for the Assign Reinforcements state.
   *
   * <p>This method clears the screen, renders the title, displays the current phase, and then shows
   * any messages and errors.
   *
   * @param p_state the state object representing the assign reinforcements phase
   */
  @Override
  public void render(AssignReinforcementsState p_state) {
    clear();
    renderTitleBanner(p_state);
    renderCommandSyntaxDescriptions(p_state);
    renderMessageSection();
    // renderCommandPrompt();
    // renderContinuePrompt();
  }

  /**
   * Renders the UI for the Issue Orders state.
   *
   * <p>This method clears the screen, renders the title, displays the current phase, shows a
   * summary of issue orders along with messages, errors, and a command prompt.
   *
   * @param p_state the state object representing the issue orders phase
   */
  @Override
  public void render(IssueOrdersState p_state) {
    clear();
    renderTitleBanner(p_state);
    renderIssueOrdersSummary(p_state);
    if (p_state.consumeMapDisplayFlag()) {
      renderMapSection(d_mapRenderer.renderInGameMap(d_gameplayContext.getMap()));
    }
    renderCommandSyntaxDescriptions(p_state);
    renderMessageSection();
    renderCommandPrompt();
  }

  /**
   * Renders the UI for the Execute Orders state.
   *
   * <p>This method clears the screen, renders the title, and then displays any messages and errors.
   *
   * @param p_state the state object representing the execute orders phase
   */
  @Override
  public void render(ExecuteOrdersState p_state) {
    clear();
    renderTitleBanner(p_state);
    renderMessageSection();
    renderCommandPrompt();
  }

  @Override
  public void render(MapEditorState p_state) {
    clear();
    renderTitleBanner(p_state);
    if (p_state.consumeMapDisplayFlag()) {
      renderMapSection(d_mapRenderer.renderPreGameMap(d_mapEditorContext.getMap()));
    }
    renderCommandSyntaxDescriptions(p_state);
    renderMessageSection();
    renderCommandPrompt();
  }

  /**
   * Renders the command syntax descriptions from the game state using subdued color and left
   * alignment. If the command list is non-empty, a blue border is rendered above the header,
   * followed by the header ("Available Commands:"), an underline matching the header's length, and
   * then the list of commands, each indented for clarity.
   *
   * @param p_state the game state used to retrieve the command syntax descriptions
   */
  private void renderCommandSyntaxDescriptions(GameState p_state) {
    Collection<String> commands = p_state.getCommandSyntaxDescriptions();

    final int width = 80; // Total width for the blue border.
    final String reset = "\u001B[0m";
    final String subdued = "\u001B[90m"; // Light gray for subdued appearance.
    final String borderColor = "\u001B[1;34m"; // Bold blue for borders.

    // If there are no commands, omit rendering.
    if (commands == null || commands.isEmpty()) {
      return;
    }

    // Render a blue border above the header.
    d_out.println(borderColor + "-".repeat(width) + reset);

    // Header for the command list.
    String header = "Available Commands";
    d_out.println(subdued + header + reset);
    // Render an underline that matches the header's length.
    d_out.println(subdued + "-".repeat(header.length() + 1) + reset);

    // Render each command, indented for clarity.
    for (String command : commands) {
      if (!command.trim().isEmpty()) {
        d_out.println(subdued + "  " + command + reset);
      }
    }
  }

  /**
   * Renders a summary of orders issued by players.
   *
   * <p>This method formats and displays the current status of players, including their
   * reinforcements, turn order, orders, and controlled countries. It uses different text colors for
   * emphasis and provides a structured view for better readability.
   *
   * @param p_state the game state representing the issue orders phase
   */
  private void renderIssueOrdersSummary(IssueOrdersState p_state) {
    Collection<Player> l_players = p_state.getPlayers();
    Player l_currentPlayer = p_state.getCurrentPlayer();

    if (l_currentPlayer == null) {
      return;
    }

    final String reset = "\u001B[0m";
    final String headerColor = "\u001B[1;33m"; // Bold yellow for headers
    final String valueColor = "\u001B[1;37m"; // Bold white for normal values
    final String yourTurnColor = "\u001B[1;32m"; // Bold green for "Your Turn"
    final String doneColor = "\u001B[1;34m"; // Bold blue for "Done"

    // Define fixed column widths.
    int col1Width = 15;
    int col2Width = 20;
    int col3Width = 12;
    int col4Width = 20;
    int col5Width = 45;
    int col6Width = 30;

    // Build and print table header.
    String headerLine =
        padRight(headerColor + "Player" + reset, col1Width)
            + " "
            + padRight(headerColor + "Reinforcements" + reset, col2Width)
            + " "
            + padRight(headerColor + "Turn" + reset, col3Width)
            + " "
            + padRight(headerColor + "Cards" + reset, col4Width)
            + " "
            + padRight(headerColor + "Orders" + reset, col5Width)
            + " "
            + padRight(headerColor + "Countries" + reset, col6Width);
    System.out.println(headerLine);

    String separatorLine =
        padRight(headerColor + "-------" + reset, col1Width)
            + " "
            + padRight(headerColor + "---------------" + reset, col2Width)
            + " "
            + padRight(headerColor + "-----" + reset, col3Width)
            + " "
            + padRight(headerColor + "------" + reset, col4Width)
            + " "
            + padRight(headerColor + "-------" + reset, col5Width)
            + " "
            + padRight(headerColor + "----------" + reset, col6Width);
    System.out.println(separatorLine);

    // Render each player's orders and countries.
    for (Player p_player : l_players) {
      List<String> orders = p_player.getOrders().stream().map(Order::getSummary).toList();
      List<String> cards = p_player.getCards().stream().map(Card::toString).toList();
      List<String> countries = p_player.getCountries().stream().map(Country::getSummary).toList();
      int maxRows = Math.max(orders.size(), countries.size());

      for (int i = 0; i < maxRows; i++) {
        String playerName =
            (i == 0
                ? padRight(valueColor + p_player.getName() + reset, col1Width)
                : padRight("", col1Width));

        String reinforcements = "";
        if (i == 0) {
          reinforcements =
              padRight(
                  valueColor
                      + p_player.getTotalReinforcements()
                      + " ("
                      + p_player.getAvailableReinforcements()
                      + " Available)"
                      + reset,
                  col2Width);
        } else {
          reinforcements = padRight("", col2Width);
        }

        String currentTurn = "";
        if (i == 0) {
          if (p_state.hasEndedRound(p_player)) {
            currentTurn = padRight(doneColor + "Done" + reset, col3Width);
          } else if (p_player.equals(l_currentPlayer)) {
            currentTurn = padRight(yourTurnColor + "Your Turn" + reset, col3Width);
          } else {
            currentTurn = padRight(valueColor + "Waiting" + reset, col3Width);
          }
        } else {
          currentTurn = padRight("", col3Width);
        }

        String cardString =
            padRight(i < cards.size() ? valueColor + cards.get(i) + reset : "", col4Width);
        String orderSummary =
            padRight(i < orders.size() ? valueColor + orders.get(i) + reset : "", col5Width);
        String countrySummary =
            padRight(i < countries.size() ? valueColor + countries.get(i) + reset : "", col6Width);

        System.out.println(
            playerName
                + " "
                + reinforcements
                + " "
                + currentTurn
                + " "
                + cardString
                + " "
                + orderSummary
                + " "
                + countrySummary);
      }
      System.out.println();
    }
  }

  /**
   * Pads the input string to the specified width based on its visible length (excluding ANSI
   * codes).
   *
   * @param input the string to pad (may include ANSI escape codes)
   * @param width the target width for the visible text
   * @return the input string padded with spaces to reach the target width
   */
  private String padRight(String input, int width) {
    String plainText = stripAnsiCodes(input);
    int visibleLength = plainText.length();
    if (visibleLength >= width) {
      return input;
    }
    int padCount = width - visibleLength;
    return input + " ".repeat(padCount);
  }

  /**
   * Renders the map section.
   *
   * @param p_mapRendering the string representation of the map.
   */
  private void renderMapSection(String p_mapRendering) {
    final int width = 80; // Border width.
    final String reset = "\u001B[0m";
    final String borderColor = "\u001B[1;34m"; // Bold blue for borders.
    String border = borderColor + "-".repeat(width) + reset;
    d_out.println(border);
    d_out.println(p_mapRendering);
  }

  /**
   * Renders the command section which includes any messages or errors from the previous command,
   * and then displays the command prompt. - The horizontal border is rendered in bold blue. - Error
   * messages are printed without any prefix. - If there are no messages or errors, the borders are
   * omitted.
   */
  private void renderMessageSection() {
    final int width = 80; // Total width for the border.
    final String reset = "\u001B[0m";
    final String borderColor = "\u001B[1;34m"; // Bold blue for borders.
    final String msgColor = "\u001B[1;37m"; // Bold white for messages.
    final String errColor = "\u001B[1;31m"; // Bold red for errors.

    // Collect messages and errors.
    Collection<String> messages = d_gameContext.consumeMessages();
    Collection<String> errors = d_gameContext.consumeErrors();

    // Determine if there is any content to display.
    boolean hasContent = false;
    if (messages != null) {
      for (String msg : messages) {
        if (!msg.trim().isEmpty()) {
          hasContent = true;
          break;
        }
      }
    }
    if (!hasContent && errors != null) {
      for (String err : errors) {
        if (!err.trim().isEmpty()) {
          hasContent = true;
          break;
        }
      }
    }

    // If there are messages or errors, render them with a top border.
    String border = borderColor + "-".repeat(width) + reset;
    if (hasContent) {
      d_out.println(border);
      if (messages != null) {
        for (String msg : messages) {
          if (!msg.trim().isEmpty()) {
            d_out.println(msgColor + msg + reset);
          }
        }
      }
      if (errors != null) {
        for (String err : errors) {
          if (!err.trim().isEmpty()) {
            d_out.println(errColor + err + reset);
          }
        }
      }
    }
    d_out.println(border);
  }

  /** Renders the continue prompt message to indicate the player should proceed. */
  private void renderContinuePrompt() {
    final String reset = "\u001B[0m";
    final String textColor = "\u001B[1;37m"; // Bold white for text.
    d_out.print(textColor + "Press Enter to continue... " + reset);
  }

  /** Renders the command prompt message to indicate the player should enter command. */
  private void renderCommandPrompt() {
    final String reset = "\u001B[0m";
    final String textColor = "\u001B[1;37m"; // Bold white for text.
    d_out.print(textColor + "> " + reset);
  }

  /** Clears the console screen. */
  private void clear() {
    d_out.print("\033[H\033[2J");
    d_out.flush();
  }

  /**
   * Displays a striking game title banner that incorporates the current game phase. The banner uses
   * varied ANSI colors for high contrast on a dark background and arranges the title ("WARZONE"),
   * developer ("by FANTM"), and phase information in a single row with three columns. There are no
   * vertical borders between the columns.
   *
   * @param p_state the game state used to retrieve the current phase
   */
  private void renderTitleBanner(GameState p_state) {
    String phase = p_state.getPhase();
    final int width = 80; // Total banner width
    final String reset = "\u001B[0m";
    // Brighter colors for improved contrast.
    final String boldWhite = "\u001B[1;37m"; // Title color: WARZONE
    final String boldRed = "\u001B[1;31m"; // Developer color: by FANTM
    final String boldYellow = "\u001B[1;33m"; // Phase color: Phase: <phase>
    final String boldBlue = "\u001B[1;34m"; // Border color

    // Create top and bottom borders as a solid line with no vertical borders.
    String border = boldBlue + "-".repeat(width) + reset;

    // Calculate available width for 3 columns with 2 single-space separators.
    // Total space for columns = width - 2 = 78 characters.
    int colWidth = 78 / 3; // 26 characters per column (26 * 3 = 78)

    // Create three centered cells:
    String cell1 = centerText(boldWhite + "WARZONE" + reset, colWidth);
    String cell2 = centerText(boldRed + "by FANTM" + reset, colWidth);
    String cell3 = centerText(boldYellow + "Phase: " + phase + reset, colWidth);

    // Join the cells with a single space between each column.
    String contentLine = cell1 + " " + cell2 + " " + cell3;

    // Print the banner.
    d_out.println(border);
    d_out.println(contentLine);
    d_out.println(border);
    d_out.println();
  }

  /**
   * Centers the given text within a string of the specified width. ANSI escape codes are removed
   * when calculating the visible length.
   *
   * @param text the text to center (may include ANSI codes)
   * @param width the total width for the resulting string
   * @return the centered string padded with spaces
   */
  private String centerText(String text, int width) {
    String plainText = stripAnsiCodes(text);
    if (plainText.length() >= width) {
      return text;
    }
    int leftPadding = (width - plainText.length()) / 2;
    int rightPadding = width - plainText.length() - leftPadding;
    return " ".repeat(leftPadding) + text + " ".repeat(rightPadding);
  }

  /**
   * Removes ANSI escape codes from the input string.
   *
   * @param input the string that may contain ANSI escape sequences
   * @return the input string with ANSI escape codes removed
   */
  private String stripAnsiCodes(String input) {
    return input.replaceAll("\u001B\\[[;\\d]*m", "");
  }

  /**
   * Renders a lobby summary with a single column for player names. If no players are present,
   * "(None)" is displayed.
   *
   * @param p_state the current lobby state
   */
  private void renderLobbySummary(LobbyState p_state) {
    Collection<Player> players = p_state.getPlayers();
    int columnWidth =
        Math.max(
                "Players".length(),
                players.stream().mapToInt(p -> p.getName().length()).max().orElse(0))
            + 1;

    final String reset = "\u001B[0m";
    final String textColor = "\u001B[1;37m"; // Bold white for text.
    final String headerColor = "\u001B[1;33m"; // Bold yellow for header.

    d_out.println(headerColor + "Players" + reset);
    d_out.println(headerColor + "-".repeat(columnWidth) + reset);

    if (players.isEmpty()) {
      d_out.println(textColor + "(None)" + reset);
    } else {
      players.forEach(p -> d_out.println(textColor + p.getName() + reset));
    }

    d_out.println();
  }

  /**
   * Renders the UI for the Award Cards state.
   *
   * <p>This method clears the screen, renders the title, and then displays any messages and errors.
   *
   * @param p_state the state object representing the award cards phase
   */
  @Override
  public void render(AwardCardsState p_state) {
    clear();
    renderMessageSection();
    // renderTitleBanner(p_state);
    // renderContinuePrompt();
  }
}
