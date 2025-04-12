package ca.concordia.fantm.warzone.application.command;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.context.GameplayContext;
import ca.concordia.fantm.warzone.application.exceptions.MapStorageException;
import ca.concordia.fantm.warzone.application.factory.MapStorageFactory;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.application.state.LobbyState;
import ca.concordia.fantm.warzone.application.storage.MapStorage;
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

/**
 * Unit test class for {@link LoadMapCommand}. It verifies the behavior of the LoadMapCommand,
 * including validation, exception handling, and interactions with dependencies such as {@link
 * MapStorage} and {@link ValidateMapService}.
 */
@ExtendWith(MockitoExtension.class)
class LoadMapCommandTest {
  /** Mocked instance of {@link MapStorage}. */
  @Mock private MapStorage d_mapStorageMock;

  /** Mocked instance of {@link MapStorageFactory}. */
  @Mock private MapStorageFactory d_mapStorageFactoryMock;

  /** Mocked instance of {@link GameContext}. */
  @Mock private GameContext d_gameContextMock;

  /** The instance of gameplay context, which holds the current game map state. */
  @Mock private GameplayContext d_gameplayContextMock;

  /** Mocked instance of {@link ValidateMapService}. */
  @Mock private ValidateMapService d_validateMapServiceMock;

  /** An instance of {@link LoadMapCommand}. */
  private LoadMapCommand d_loadMapCommand;

  /**
   * Sets up the test environment before each test case execution. Initializes {@link
   * LoadMapCommand} with mock dependencies.
   */
  @BeforeEach
  void setUp() {
    d_loadMapCommand =
        new LoadMapCommand(
            List.of("world.map"),
            Collections.emptyList(),
            d_mapStorageFactoryMock,
            d_gameContextMock,
            d_gameplayContextMock,
            d_validateMapServiceMock);
  }

  /**
   * Tests the constructor of {@link LoadMapCommand} with valid parameters. Ensures that no
   * exceptions are thrown.
   */
  @Test
  void testConstructor_ValidCommand() {
    assertDoesNotThrow(
        () ->
            new LoadMapCommand(
                List.of("world.map"),
                Collections.emptyList(),
                d_mapStorageFactoryMock,
                d_gameContextMock,
                d_gameplayContextMock,
                d_validateMapServiceMock));
  }

  /**
   * Tests the constructor of {@link LoadMapCommand} when provided with invalid parameters. Expects
   * an {@link IllegalArgumentException} to be thrown.
   */
  @Test
  void testConstructor_InvalidParameters() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new LoadMapCommand(
                Collections.emptyList(),
                Collections.emptyList(),
                d_mapStorageFactoryMock,
                d_gameContextMock,
                d_gameplayContextMock,
                d_validateMapServiceMock));
  }

  /**
   * Tests the constructor of {@link LoadMapCommand} when invalid options are provided. Expects an
   * {@link IllegalArgumentException} to be thrown.
   */
  @Test
  void testConstructor_InvalidOptions() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new LoadMapCommand(
                List.of("world.map"),
                List.of(mock(Option.class)),
                d_mapStorageFactoryMock,
                d_gameContextMock,
                d_gameplayContextMock,
                d_validateMapServiceMock));
  }

  /**
   * Tests the {@link LoadMapCommand#execute(GameState)} method with a successful map load. Ensures
   * that the map is loaded, validated, and assigned correctly, and that the game state transitions
   * to {@link LobbyState}.
   *
   * @throws MapStorageException if there is an issue loading the map
   * @throws InvalidMapException if the map fails validation
   */
  @Test
  void testExecute_SuccessfulMapLoad() throws MapStorageException, InvalidMapException {
    when(d_mapStorageFactoryMock.create("")).thenReturn(d_mapStorageMock);

    GameMap l_gameMapMock = mock(GameMap.class);
    when(d_mapStorageMock.load("world.map")).thenReturn(l_gameMapMock);

    // Ensure validate runs without throwing an exception
    doNothing().when(d_validateMapServiceMock).validate(l_gameMapMock);

    GameState l_newState = d_loadMapCommand.execute(mock(GameState.class));

    verify(d_gameplayContextMock).setMap(l_gameMapMock);
    assertThat(l_newState, instanceOf(LobbyState.class));
  }

  /**
   * Tests the {@link LoadMapCommand#execute(GameState)} method when a {@link MapStorageException}
   * occurs. Ensures that the current game state remains unchanged in case of an error.
   *
   * @throws MapStorageException if the map fails to load
   */
  @Test
  void testExecute_MapStorageException() throws MapStorageException {
    when(d_mapStorageFactoryMock.create("")).thenReturn(d_mapStorageMock);

    when(d_mapStorageMock.load("world.map"))
        .thenThrow(new MapStorageException("Failed to load map."));

    GameState l_currentState = mock(GameState.class);
    GameState l_nextState = d_loadMapCommand.execute(l_currentState);

    assertThat(l_nextState, sameInstance(l_currentState));
  }
}
