package ca.concordia.fantm.warzone.application.command;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.application.state.GameplayState;
import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.application.storage.MapStorageException;
import ca.concordia.fantm.warzone.domain.GameMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GamePlayerCommandTest {


    @Mock private GameContext gameContextMock;

    @Mock private GameplayContext gameplayContextMock;

    private GamePlayerCommand gamePlayerCommand;

    @BeforeEach
    void setUp() {
        gamePlayerCommand =
                new GamePlayerCommand(
                        "gameplayer",
                        Collections.emptyList(),
                        List.of(new Option("add", List.of("name"))),
                        gameContextMock,
                        gameplayContextMock);
    }

    @Test
    void testConstructor_ValidCommand() {
        assertDoesNotThrow(
                () ->
                        new GamePlayerCommand("gameplayer",
                                Collections.emptyList(),
                                List.of(new Option("add", List.of("name"))),
                                gameContextMock,
                                gameplayContextMock));
    }

    @Test
    void testConstructor_InvalidCommandName() {
        Exception exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () ->
                                new GamePlayerCommand(
                                        "invalid",
                                        Collections.emptyList(),
                                        List.of(new Option("add", List.of("name"))),
                                        gameContextMock,
                                        gameplayContextMock));
        assertThat(
                exception.getMessage(),
                is("Invalid command name: 'invalid'. Expected command name is 'gameplayer'."));
    }

    @Test
    void testConstructor_InvalidParameters() {
        Exception exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () ->
                                new GamePlayerCommand("gameplayer",
                                        List.of("wrongParameter"),
                                        List.of(new Option("add", List.of("name"))),
                                        gameContextMock,
                                        gameplayContextMock));
        assertThat(
                exception.getMessage(),
                is("Invalid parameters for 'gameplayer' command. Expected no parameters."));
    }

    @Test
    void testConstructor_InvalidOptions() {
        Exception exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () ->
                                new GamePlayerCommand(
                                        "gameplayer",
                                        Collections.emptyList(),
                                        List.of(),
                                        gameContextMock,
                                        gameplayContextMock));
        assertThat(exception.getMessage(), is("Expected an option, but none provided. Allowed options are 'add' or 'remove'."));
    }


}
