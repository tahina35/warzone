package ca.concordia.fantm.warzone.application.command;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.application.state.GameplayState;
import ca.concordia.fantm.warzone.application.state.StartupState;
import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.application.storage.MapStorageException;
import ca.concordia.fantm.warzone.domain.GameMap;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LoadMapCommandTest {
  @Mock private MapStorage mapStorageMock;

  @Mock private GameContext gameContextMock;

  @Mock private GameplayContext gameplayContextMock;

  private LoadMapCommand loadMapCommand;

  @BeforeEach
  void setUp() {
    loadMapCommand =
        new LoadMapCommand(
            "loadmap",
            List.of("world.map"),
            Collections.emptyList(),
            mapStorageMock,
            gameContextMock,
            gameplayContextMock);
  }

  @Test
  void testConstructor_ValidCommand() {
    assertDoesNotThrow(
        () ->
            new LoadMapCommand(
                "loadmap",
                List.of("world.map"),
                Collections.emptyList(),
                mapStorageMock,
                gameContextMock,
                gameplayContextMock));
  }

  @Test
  void testConstructor_InvalidCommandName() {
    Exception exception =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                new LoadMapCommand(
                    "invalid",
                    List.of("world.map"),
                    Collections.emptyList(),
                    mapStorageMock,
                    gameContextMock,
                    gameplayContextMock));
    assertThat(
        exception.getMessage(),
        is("Invalid command name: 'invalid'. Expected command name is 'loadmap'."));
  }

  @Test
  void testConstructor_InvalidParameters() {
    Exception exception =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                new LoadMapCommand(
                    "loadmap",
                    Collections.emptyList(),
                    Collections.emptyList(),
                    mapStorageMock,
                    gameContextMock,
                    gameplayContextMock));
    assertThat(
        exception.getMessage(),
        is("The 'loadmap' command expects a single parameter: the filename."));
  }

  @Test
  void testConstructor_InvalidOptions() {
    Exception exception =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                new LoadMapCommand(
                    "loadmap",
                    List.of("world.map"),
                    List.of(mock(Option.class)),
                    mapStorageMock,
                    gameContextMock,
                    gameplayContextMock));
    assertThat(exception.getMessage(), is("The 'loadmap' command does not expect any options."));
  }

  @Test
  void testExecute_SuccessfulMapLoad() throws MapStorageException {
    GameMap gameMapMock = mock(GameMap.class);
    when(mapStorageMock.load("world.map")).thenReturn(gameMapMock);

    GameState newState = loadMapCommand.execute(mock(GameState.class));

    verify(gameplayContextMock).setMap(gameMapMock);
    verify(gameContextMock).addMessage("Map loaded.");
    verify(gameContextMock).addMessage("Starting game.");
    assertThat(newState, instanceOf(StartupState.class));
  }

  @Test
  void testExecute_MapStorageException() throws MapStorageException {
    when(mapStorageMock.load("world.map"))
        .thenThrow(new MapStorageException("Failed to load map."));

    GameState currentState = mock(GameState.class);
    GameState newState = loadMapCommand.execute(currentState);

    verify(gameContextMock).addError("Failed to load map.");
    assertThat(newState, sameInstance(currentState));
  }
}
