package ca.concordia.fantm.warzone.application.command;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.application.storage.MapStorageException;
import ca.concordia.fantm.warzone.domain.service.ValidateMapService;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class SaveMapCommandTest {

  @Mock private MapStorage d_mapStorageMock;

  @Mock private GameContext d_gameContextMock;

  @Mock private ValidateMapService d_validateMapServiceMock;

  private SaveMapCommand d_saveMapCommand;

  @BeforeEach
  void setUp() {
    d_saveMapCommand =
        new SaveMapCommand(
            List.of("world.map"),
            Collections.emptyList(),
            d_mapStorageMock,
            d_gameContextMock,
            d_validateMapServiceMock);
  }

  @Test
  void testConstructor_ValidCommand() {
    assertDoesNotThrow(
        () ->
            new SaveMapCommand(
                List.of("world.map"),
                Collections.emptyList(),
                d_mapStorageMock,
                d_gameContextMock,
                d_validateMapServiceMock));
  }

  @Test
  void testConstructor_InvalidParameters() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new SaveMapCommand(
                Collections.emptyList(),
                Collections.emptyList(),
                d_mapStorageMock,
                d_gameContextMock,
                d_validateMapServiceMock));
  }

  @Test
  void testConstructor_InvalidOptions() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new SaveMapCommand(
                List.of("world.map"),
                List.of(mock(Option.class)),
                d_mapStorageMock,
                d_gameContextMock,
                d_validateMapServiceMock));
  }

  @Test
  void testExecute_SuccessfulMapSave() throws MapStorageException {
    GameState l_currentState = mock(GameState.class);
    GameState l_newState = d_saveMapCommand.execute(l_currentState);

    verify(d_mapStorageMock).save("world.map");
    verify(d_gameContextMock).addMessage("Successfully saved map file 'world.map'.");
    assertThat(l_newState, sameInstance(l_currentState));
  }

  @Test
  void testExecute_MapStorageException() throws MapStorageException {
    doThrow(new MapStorageException("Failed to save map."))
        .when(d_mapStorageMock)
        .save("world.map");

    GameState l_currentState = mock(GameState.class);
    GameState l_nextState = d_saveMapCommand.execute(l_currentState);

    verify(d_mapStorageMock).save("world.map");
    verify(d_gameContextMock).addError("Failed to save map: Failed to save map.");
    assertThat(l_nextState, sameInstance(l_currentState));
  }
}
