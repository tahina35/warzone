package ca.concordia.fantm.warzone.application.command;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.application.state.LobbyState;
import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.application.storage.MapStorageException;
import ca.concordia.fantm.warzone.domain.GameMap;
import ca.concordia.fantm.warzone.domain.exceptions.InvalidMapException;
import ca.concordia.fantm.warzone.domain.service.ValidateMapService;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LoadMapCommandTest {

  @Mock private MapStorage d_mapStorageMock;
  @Mock private GameContext d_gameContextMock;
  @Mock private GameplayContext d_gameplayContextMock;
  @Mock private ValidateMapService d_validateMapServiceMock;

  private LoadMapCommand d_loadMapCommand;

  @BeforeEach
  void setUp() {
    d_loadMapCommand =
        new LoadMapCommand(
            List.of("world.map"),
            Collections.emptyList(),
            d_mapStorageMock,
            d_gameContextMock,
            d_gameplayContextMock,
            d_validateMapServiceMock);
  }

  @Test
  void testConstructor_ValidCommand() {
    assertDoesNotThrow(
        () ->
            new LoadMapCommand(
                List.of("world.map"),
                Collections.emptyList(),
                d_mapStorageMock,
                d_gameContextMock,
                d_gameplayContextMock,
                d_validateMapServiceMock));
  }

  @Test
  void testConstructor_InvalidParameters() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new LoadMapCommand(
                Collections.emptyList(),
                Collections.emptyList(),
                d_mapStorageMock,
                d_gameContextMock,
                d_gameplayContextMock,
                d_validateMapServiceMock));
  }

  @Test
  void testConstructor_InvalidOptions() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new LoadMapCommand(
                List.of("world.map"),
                List.of(mock(Option.class)),
                d_mapStorageMock,
                d_gameContextMock,
                d_gameplayContextMock,
                d_validateMapServiceMock));
  }

  @Test
  void testExecute_SuccessfulMapLoad() throws MapStorageException, InvalidMapException {
    GameMap l_gameMapMock = mock(GameMap.class);
    when(d_mapStorageMock.load("world.map")).thenReturn(l_gameMapMock);

    // Ensure validate runs without throwing an exception
    doNothing().when(d_validateMapServiceMock).validate(l_gameMapMock);

    GameState l_newState = d_loadMapCommand.execute(mock(GameState.class));

    verify(d_gameplayContextMock).setMap(l_gameMapMock);
    assertThat(l_newState, instanceOf(LobbyState.class));
  }

  @Test
  void testExecute_MapStorageException() throws MapStorageException {
    when(d_mapStorageMock.load("world.map"))
        .thenThrow(new MapStorageException("Failed to load map."));

    GameState l_currentState = mock(GameState.class);
    GameState l_nextState = d_loadMapCommand.execute(l_currentState);

    assertThat(l_nextState, sameInstance(l_currentState));
  }
}
