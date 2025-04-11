package ca.concordia.fantm.warzone.application.command;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.MapEditorContext;
import ca.concordia.fantm.warzone.application.exceptions.MapStorageException;
import ca.concordia.fantm.warzone.application.factory.MapStorageFactory;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.domain.GameMap;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for validating the functionality of the {@link EditMapCommand} class.
 *
 * <p>This test suite verifies that the constructor performs proper validation on the input
 * parameters and options. It ensures that any invalid inputs result in an appropriate {@link
 * IllegalArgumentException}.
 */
@ExtendWith(MockitoExtension.class)
public class EditMapCommandTest {
  /** Default constructor for EditMapCommandTest. */
  public EditMapCommandTest() {}

  @Mock private MapStorage d_mapStorageMock;

  @Mock private MapStorageFactory d_mapStorageFactoryMock;

  /** Mocked instance of {@link GameContext}. */
  @Mock private GameContext d_gameContextMock;

  @Mock private MapEditorContext d_mapEditorContextMock;

  private EditMapCommand d_editMapCommand;

  @BeforeEach
  void setup() {
    d_editMapCommand =
        new EditMapCommand(
            List.of("world.map"),
            Collections.emptyList(),
            d_mapStorageMock,
            d_mapStorageFactoryMock,
            d_mapEditorContextMock,
            d_gameContextMock);
  }

  @Test
  void testConstructor_ValidCommand() {
    assertDoesNotThrow(
        () ->
            new EditMapCommand(
                List.of("world.map"),
                Collections.emptyList(),
                d_mapStorageMock,
                d_mapStorageFactoryMock,
                d_mapEditorContextMock,
                d_gameContextMock));
  }

  @Test
  void testConstructor_InvalidParameters() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new EditMapCommand(
                Collections.emptyList(),
                Collections.emptyList(),
                d_mapStorageMock,
                d_mapStorageFactoryMock,
                d_mapEditorContextMock,
                d_gameContextMock));
  }

  @Test
  void testConstructor_InvalidOptions() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new EditMapCommand(
                List.of("world.map"),
                List.of(mock(Option.class)),
                d_mapStorageMock,
                d_mapStorageFactoryMock,
                d_mapEditorContextMock,
                d_gameContextMock));
  }

  @Test
  void testExecute_SuccessfulMapLoad() throws MapStorageException {
    GameMap l_gameMapMock = mock(GameMap.class);

    when(d_mapStorageFactoryMock.create("")).thenReturn(d_mapStorageMock);

    when(d_mapStorageMock.load("world.map")).thenReturn(l_gameMapMock);

    GameState l_currentState = mock(GameState.class);
    GameState l_newState = d_editMapCommand.execute(l_currentState);

    verify(d_gameContextMock, never()).addError(anyString());
    assertThat(l_newState, sameInstance(l_currentState));
  }

  @Test
  void testExecute_MapStorageException() throws MapStorageException {
    when(d_mapStorageFactoryMock.create("")).thenReturn(d_mapStorageMock);

    when(d_mapStorageMock.load("world.map"))
        .thenThrow(new MapStorageException("Failed to load map."));

    GameState l_currentState = mock(GameState.class);
    GameState l_newState = d_editMapCommand.execute(l_currentState);

    verify(d_gameContextMock).addError(anyString());
    assertThat(l_newState, sameInstance(l_currentState));
  }
}
