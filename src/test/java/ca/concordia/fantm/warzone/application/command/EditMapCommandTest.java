package ca.concordia.fantm.warzone.application.command;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.MapEditorContext;
import ca.concordia.fantm.warzone.application.state.GameState;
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
public class EditMapCommandTest {
  @Mock private MapStorage mapStorageMock;

  @Mock private GameContext gameContextMock;

  @Mock private MapEditorContext mapEditorContextMock;

  private EditMapCommand editMapCommand;

  @BeforeEach
  void setup() {
    editMapCommand =
        new EditMapCommand(
            "editmap",
            List.of("world"),
            Collections.emptyList(),
            mapStorageMock,
            mapEditorContextMock,
            gameContextMock);
  }

  @Test
  void testConstructor_ValidCommand() {
    assertDoesNotThrow(
        () ->
            new EditMapCommand(
                "editmap",
                List.of("world"),
                Collections.emptyList(),
                mapStorageMock,
                mapEditorContextMock,
                gameContextMock));
  }

  @Test
  void testConstructor_InvalidCommandName() {
    Exception exception =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                new EditMapCommand(
                    "invalid",
                    List.of("world"),
                    Collections.emptyList(),
                    mapStorageMock,
                    mapEditorContextMock,
                    gameContextMock));
    assertThat(
        exception.getMessage(),
        is("Invalid command name: 'invalid'. Expected command name is 'editmap'."));
  }

  @Test
  void testConstructor_InvalidParameters() {
    Exception exception =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                new EditMapCommand(
                    "editmap",
                    Collections.emptyList(),
                    Collections.emptyList(),
                    mapStorageMock,
                    mapEditorContextMock,
                    gameContextMock));
    assertThat(
        exception.getMessage(),
        is(
            "Invalid parameters for 'editmap' command. Expected exactly 1 parameter, but received 0."));
  }

  @Test
  void testConstructor_InvalidOptions() {
    Exception exception =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                new EditMapCommand(
                    "editmap",
                    List.of("world"),
                    List.of(mock(Option.class)),
                    mapStorageMock,
                    mapEditorContextMock,
                    gameContextMock));
    assertThat(exception.getMessage(), is("The 'editmap' command does not expect any options."));
  }

  @Test
  void testExecute_SuccessfulMapLoad() throws MapStorageException {
    GameMap gameMapMock = mock(GameMap.class);

    when(mapStorageMock.load("world")).thenReturn(gameMapMock);

    GameState currentState = mock(GameState.class);
    GameState newState = editMapCommand.execute(currentState);

    verify(gameContextMock).addMessage("Successfully loaded 'world' into the map editor.");
    assertThat(newState, sameInstance(currentState));
  }

  @Test
  void testExecute_MapStorageException() throws MapStorageException {
    when(mapStorageMock.load("world")).thenThrow(new MapStorageException("Failed to load map."));

    GameState currentState = mock(GameState.class);
    GameState newState = editMapCommand.execute(currentState);

    verify(gameContextMock).addError("Failed to load map.");
    assertThat(newState, sameInstance(currentState));
  }
}
