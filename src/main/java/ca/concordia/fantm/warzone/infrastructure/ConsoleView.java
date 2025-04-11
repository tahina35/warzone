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
import ca.concordia.fantm.warzone.domain.service.GameResult;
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
   * Renders the TournamentResultsState.
   *
   * @param p_state state to render
   */
  @Override
  public void render(TournamentResultsState p_state) {
    clear();
    renderTitleBanner(p_state);
    renderTournamentResultsSection(p_state.getResults());
    d_gameContext.consumeMessages(); // Clear messages
    d_gameContext.consumeErrors(); // Clear errors
    renderMessageSection();
    renderContinuePrompt();
  }

  private void renderTournamentResultsSection(List<GameResult> p_results) {
    if (p_results == null || p_results.isEmpty()) {
      d_out.println("No tournament results available.");
      return;
    }

    // ANSI color codes for styling.
    final String l_reset = "\u001B[0m";
    final String l_headerColor = "\u001B[1;33m"; // Bold yellow for headers
    final String l_valueColor = "\u001B[1;37m"; // Bold white for values

    // Define fixed column widths.
    int l_mapNameColWidth = 20;
    int l_gameNumberColWidth = 15;
    int l_winnerColWidth = 20;

    // Build and print the table header.
    String headerLine =
        padRight(l_headerColor + "Map Name" + l_reset, l_mapNameColWidth)
            + " "
            + padRight(l_headerColor + "Game Number" + l_reset, l_gameNumberColWidth)
            + " "
            + padRight(l_headerColor + "Winner" + l_reset, l_winnerColWidth);
    d_out.println(headerLine);

    // Build and print the separator line.
    String separatorLine =
        padRight(l_headerColor + "--------------------" + l_reset, l_mapNameColWidth)
            + " "
            + padRight(l_headerColor + "---------------" + l_reset, l_gameNumberColWidth)
            + " "
            + padRight(l_headerColor + "--------------------" + l_reset, l_winnerColWidth);
    d_out.println(separatorLine);

    // Render each game result.
    for (GameResult result : p_results) {
      // Use "-" to denote a draw if winner is null.
      String winnerDisplay = (result.getWinner() == null ? "-" : result.getWinner());

      String row =
          padRight(l_valueColor + result.getMapName() + l_reset, l_mapNameColWidth)
              + " "
              + padRight(l_valueColor + result.getGameNumber() + l_reset, l_gameNumberColWidth)
              + " "
              + padRight(l_valueColor + winnerDisplay + l_reset, l_winnerColWidth);
      d_out.println(row);
    }
    d_out.println();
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
    Collection<String> l_commands = p_state.getCommandSyntaxDescriptions();

    final int l_width = 80; // Total width for the blue border.
    final String l_reset = "\u001B[0m";
    final String l_subdued = "\u001B[90m"; // Light gray for subdued appearance.
    final String l_borderColor = "\u001B[1;34m"; // Bold blue for borders.

    // If there are no commands, omit rendering.
    if (l_commands == null || l_commands.isEmpty()) {
      return;
    }

    // Render a blue border above the header.
    d_out.println(l_borderColor + "-".repeat(l_width) + l_reset);

    // Header for the command list.
    String l_header = "Available Commands";
    d_out.println(l_subdued + l_header + l_reset);
    // Render an underline that matches the header's length.
    d_out.println(l_subdued + "-".repeat(l_header.length() + 1) + l_reset);

    // Render each command, indented for clarity.
    for (String l_command : l_commands) {
      if (!l_command.trim().isEmpty()) {
        d_out.println(l_subdued + "  " + l_command + l_reset);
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

    final String l_reset = "\u001B[0m";
    final String l_headerColor = "\u001B[1;33m"; // Bold yellow for headers
    final String l_valueColor = "\u001B[1;37m"; // Bold white for normal values
    final String l_yourTurnColor = "\u001B[1;32m"; // Bold green for "Your Turn"
    final String l_doneColor = "\u001B[1;34m"; // Bold blue for "Done"

    // Define fixed column widths.
    int l_col1Width = 15;
    int l_col2Width = 20;
    int l_col3Width = 12;
    int l_col4Width = 20;
    int l_col5Width = 45;
    int l_col6Width = 30;

    // Build and print table header.
    String l_headerLine =
        padRight(l_headerColor + "Player" + l_reset, l_col1Width)
            + " "
            + padRight(l_headerColor + "Reinforcements" + l_reset, l_col2Width)
            + " "
            + padRight(l_headerColor + "Turn" + l_reset, l_col3Width)
            + " "
            + padRight(l_headerColor + "Cards" + l_reset, l_col4Width)
            + " "
            + padRight(l_headerColor + "Orders" + l_reset, l_col5Width)
            + " "
            + padRight(l_headerColor + "Countries" + l_reset, l_col6Width);
    System.out.println(l_headerLine);

    String l_separatorLine =
        padRight(l_headerColor + "-------" + l_reset, l_col1Width)
            + " "
            + padRight(l_headerColor + "---------------" + l_reset, l_col2Width)
            + " "
            + padRight(l_headerColor + "-----" + l_reset, l_col3Width)
            + " "
            + padRight(l_headerColor + "------" + l_reset, l_col4Width)
            + " "
            + padRight(l_headerColor + "-------" + l_reset, l_col5Width)
            + " "
            + padRight(l_headerColor + "----------" + l_reset, l_col6Width);
    System.out.println(l_separatorLine);

    // Render each player's orders and countries.
    for (Player p_player : l_players) {
      List<String> l_orders = p_player.getOrders().stream().map(Order::getSummary).toList();
      List<String> l_cards = p_player.getCards().stream().map(Card::toString).toList();
      List<String> l_countries = p_player.getCountries().stream().map(Country::getSummary).toList();
      int l_maxRows =
          Math.max(1, Math.max(Math.max(l_orders.size(), l_countries.size()), l_cards.size()));

      for (int i = 0; i < l_maxRows; i++) {
        String l_playerName =
            (i == 0
                ? padRight(l_valueColor + p_player.getName() + l_reset, l_col1Width)
                : padRight("", l_col1Width));

        String l_reinforcements = "";
        if (i == 0) {
          l_reinforcements =
              padRight(
                  l_valueColor
                      + p_player.getReinforcements()
                      + " ("
                      + p_player.getAvailableReinforcements()
                      + " Available)"
                      + l_reset,
                  l_col2Width);
        } else {
          l_reinforcements = padRight("", l_col2Width);
        }

        String l_currentTurn = "";
        if (i == 0) {
          if (p_state.hasEndedRound(p_player)) {
            l_currentTurn = padRight(l_doneColor + "Done" + l_reset, l_col3Width);
          } else if (p_player.equals(l_currentPlayer)) {
            l_currentTurn = padRight(l_yourTurnColor + "Your Turn" + l_reset, l_col3Width);
          } else {
            l_currentTurn = padRight(l_valueColor + "Waiting" + l_reset, l_col3Width);
          }
        } else {
          l_currentTurn = padRight("", l_col3Width);
        }

        String l_cardString =
            padRight(
                i < l_cards.size() ? l_valueColor + l_cards.get(i) + l_reset : "", l_col4Width);
        String l_orderSummary =
            padRight(
                i < l_orders.size() ? l_valueColor + l_orders.get(i) + l_reset : "", l_col5Width);
        String l_countrySummary =
            padRight(
                i < l_countries.size() ? l_valueColor + l_countries.get(i) + l_reset : "",
                l_col6Width);

        System.out.println(
            l_playerName
                + " "
                + l_reinforcements
                + " "
                + l_currentTurn
                + " "
                + l_cardString
                + " "
                + l_orderSummary
                + " "
                + l_countrySummary);
      }
      System.out.println();
    }
  }

  /**
   * Pads the input string to the specified width based on its visible length (excluding ANSI
   * codes).
   *
   * @param p_input the string to pad (may include ANSI escape codes)
   * @param p_width the target width for the visible text
   * @return the input string padded with spaces to reach the target width
   */
  private String padRight(String p_input, int p_width) {
    String l_plainText = stripAnsiCodes(p_input);
    int l_visibleLength = l_plainText.length();
    if (l_visibleLength >= p_width) {
      return p_input;
    }
    int l_padCount = p_width - l_visibleLength;
    return p_input + " ".repeat(l_padCount);
  }

  /**
   * Renders the map section.
   *
   * @param p_mapRendering the string representation of the map.
   */
  private void renderMapSection(String p_mapRendering) {
    final int l_width = 80; // Border width.
    final String l_reset = "\u001B[0m";
    final String l_borderColor = "\u001B[1;34m"; // Bold blue for borders.
    String l_border = l_borderColor + "-".repeat(l_width) + l_reset;
    d_out.println(l_border);
    d_out.println(p_mapRendering);
  }

  /**
   * Renders the command section which includes any messages or errors from the previous command,
   * and then displays the command prompt. - The horizontal border is rendered in bold blue. - Error
   * messages are printed without any prefix. - If there are no messages or errors, the borders are
   * omitted.
   */
  private void renderMessageSection() {
    final int l_width = 80; // Total width for the border.
    final String l_reset = "\u001B[0m";
    final String l_borderColor = "\u001B[1;34m"; // Bold blue for borders.
    final String l_msgColor = "\u001B[1;37m"; // Bold white for messages.
    final String l_errColor = "\u001B[1;31m"; // Bold red for errors.

    // Collect messages and errors.
    Collection<String> l_messages = d_gameContext.consumeMessages();
    Collection<String> l_errors = d_gameContext.consumeErrors();

    // Determine if there is any content to display.
    boolean l_hasContent = false;
    if (l_messages != null) {
      for (String l_msg : l_messages) {
        if (!l_msg.trim().isEmpty()) {
          l_hasContent = true;
          break;
        }
      }
    }
    if (!l_hasContent && l_errors != null) {
      for (String l_err : l_errors) {
        if (!l_err.trim().isEmpty()) {
          l_hasContent = true;
          break;
        }
      }
    }

    // If there are messages or errors, render them with a top border.
    String l_border = l_borderColor + "-".repeat(l_width) + l_reset;
    if (l_hasContent) {
      d_out.println(l_border);
      if (l_messages != null) {
        for (String l_msg : l_messages) {
          if (!l_msg.trim().isEmpty()) {
            d_out.println(l_msgColor + l_msg + l_reset);
          }
        }
      }
      if (l_errors != null) {
        for (String l_err : l_errors) {
          if (!l_err.trim().isEmpty()) {
            d_out.println(l_errColor + l_err + l_reset);
          }
        }
      }
    }
    d_out.println(l_border);
  }

  /** Renders the continue prompt message to indicate the player should proceed. */
  private void renderContinuePrompt() {
    final String l_reset = "\u001B[0m";
    final String l_textColor = "\u001B[1;37m"; // Bold white for text.
    d_out.print(l_textColor + "Press Enter to continue... " + l_reset);
  }

  /** Renders the command prompt message to indicate the player should enter command. */
  private void renderCommandPrompt() {
    final String l_reset = "\u001B[0m";
    final String l_textColor = "\u001B[1;37m"; // Bold white for text.
    d_out.print(l_textColor + "> " + l_reset);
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
    final int l_width = 80; // Total banner width
    final String l_reset = "\u001B[0m";
    // Brighter colors for improved contrast.
    final String l_boldWhite = "\u001B[1;37m"; // Title color: WARZONE
    final String l_boldRed = "\u001B[1;31m"; // Developer color: by FANTM
    final String l_boldYellow = "\u001B[1;33m"; // Phase color: Phase: <phase>
    final String l_boldBlue = "\u001B[1;34m"; // Border color

    // Create top and bottom borders as a solid line with no vertical borders.
    String l_border = l_boldBlue + "-".repeat(l_width) + l_reset;

    // Calculate available width for 3 columns with 2 single-space separators.
    // Total space for columns = width - 2 = 78 characters.
    int l_colWidth = 78 / 3; // 26 characters per column (26 * 3 = 78)

    // Create three centered cells:
    String l_cell1 = centerText(l_boldWhite + "WARZONE" + l_reset, l_colWidth);
    String l_cell2 = centerText(l_boldRed + "by FANTM" + l_reset, l_colWidth);
    String l_cell3 = centerText(l_boldYellow + "Phase: " + phase + l_reset, l_colWidth);

    // Join the cells with a single space between each column.
    String l_contentLine = l_cell1 + " " + l_cell2 + " " + l_cell3;

    // Print the banner.
    d_out.println(l_border);
    d_out.println(l_contentLine);
    d_out.println(l_border);
    d_out.println();
  }

  /**
   * Centers the given text within a string of the specified width. ANSI escape codes are removed
   * when calculating the visible length.
   *
   * @param p_text the text to center (may include ANSI codes)
   * @param p_width the total width for the resulting string
   * @return the centered string padded with spaces
   */
  private String centerText(String p_text, int p_width) {
    String l_plainText = stripAnsiCodes(p_text);
    if (l_plainText.length() >= p_width) {
      return p_text;
    }
    int l_leftPadding = (p_width - l_plainText.length()) / 2;
    int l_rightPadding = p_width - l_plainText.length() - l_leftPadding;
    return " ".repeat(l_leftPadding) + p_text + " ".repeat(l_rightPadding);
  }

  /**
   * Removes ANSI escape codes from the input string.
   *
   * @param p_input the string that may contain ANSI escape sequences
   * @return the input string with ANSI escape codes removed
   */
  private String stripAnsiCodes(String p_input) {
    return p_input.replaceAll("\u001B\\[[;\\d]*m", "");
  }

  /**
   * Renders a lobby summary with a single column for player names. If no players are present,
   * "(None)" is displayed.
   *
   * @param p_state the current lobby state
   */
  private void renderLobbySummary(LobbyState p_state) {
    Collection<Player> l_players = p_state.getPlayers();
    int l_columnWidth =
        Math.max(
                "Players".length(),
                l_players.stream().mapToInt(p -> p.getName().length()).max().orElse(0))
            + 1;

    final String l_reset = "\u001B[0m";
    final String l_textColor = "\u001B[1;37m"; // Bold white for text.
    final String l_headerColor = "\u001B[1;33m"; // Bold yellow for header.

    d_out.println(l_headerColor + "Players" + l_reset);
    d_out.println(l_headerColor + "-".repeat(l_columnWidth) + l_reset);

    if (l_players.isEmpty()) {
      d_out.println(l_textColor + "(None)" + l_reset);
    } else {
      l_players.forEach(p -> d_out.println(l_textColor + p.getName() + l_reset));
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
