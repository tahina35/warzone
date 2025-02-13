package ca.concordia.fantm.warzone.application.command;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.GameplayContext;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link GamePlayerCommand}.
 * Ensures that the command behaves correctly under various scenarios.
 */
@ExtendWith(MockitoExtension.class)
public class GamePlayerCommandTest {

  /** Mocked instance of {@link GameContext}. */
  @Mock private GameContext gameContextMock;

  /** Mocked instance of {@link GameplayContext}. */
  @Mock private GameplayContext gameplayContextMock;

  /** Instance of {@link GamePlayerCommand} to be tested. */
  private GamePlayerCommand gamePlayerCommand;

//  /**
//   * Sets up the test environment before each test case execution.
//   * Initializes {@link GamePlayerCommand} with valid parameters.
//   */
//  @BeforeEach
//  void setUp() {
//    gamePlayerCommand =
//            new GamePlayerCommand(
//                    "gameplayer",
//                    Collections.emptyList(),
//                    List.of(new Option("add", List.of("name"))),
//                    gameContextMock,
//                    gameplayContextMock);
//  }
//
//  /**
//   * Tests the constructor of {@link GamePlayerCommand} with valid parameters.
//   * Ensures that no exceptions are thrown.
//   */
//  @Test
//  void testConstructor_ValidCommand() {
//    assertDoesNotThrow(
//            () ->
//                    new GamePlayerCommand(
//                            "gameplayer",
//                            Collections.emptyList(),
//                            List.of(new Option("add", List.of("name"))),
//                            gameContextMock,
//                            gameplayContextMock));
//  }
//
//  /**
//   * Tests the constructor with an invalid command name.
//   * Expects an {@link IllegalArgumentException} to be thrown.
//   */
//  @Test
//  void testConstructor_InvalidCommandName() {
//    Exception exception =
//            assertThrows(
//                    IllegalArgumentException.class,
//                    () ->
//                            new GamePlayerCommand(
//                                    "invalid",
//                                    Collections.emptyList(),
//                                    List.of(new Option("add", List.of("name"))),
//                                    gameContextMock,
//                                    gameplayContextMock));
//    assertThat(
//            exception.getMessage(),
//            is("Invalid command name: 'invalid'. Expected command name is 'gameplayer'."));
//  }
//
//  /**
//   * Tests the constructor with invalid parameters.
//   * Expects an {@link IllegalArgumentException} to be thrown.
//   */
//  @Test
//  void testConstructor_InvalidParameters() {
//    Exception exception =
//            assertThrows(
//                    IllegalArgumentException.class,
//                    () ->
//                            new GamePlayerCommand(
//                                    "gameplayer",
//                                    List.of("wrongParameter"),
//                                    List.of(new Option("add", List.of("name"))),
//                                    gameContextMock,
//                                    gameplayContextMock));
//    assertThat(
//            exception.getMessage(),
//            is("Invalid parameters for 'gameplayer' command. Expected no parameters."));
//  }
//
//  /**
//   * Tests the constructor with invalid options.
//   * Expects an {@link IllegalArgumentException} to be thrown.
//   */
//  @Test
//  void testConstructor_InvalidOptions() {
//    Exception exception =
//            assertThrows(
//                    IllegalArgumentException.class,
//                    () ->
//                            new GamePlayerCommand(
//                                    "gameplayer",
//                                    Collections.emptyList(),
//                                    List.of(),
//                                    gameContextMock,
//                                    gameplayContextMock));
//    assertThat(
//            exception.getMessage(),
//            is("Expected an option, but none provided. Allowed options are 'add' or 'remove'."));
//  }
}
