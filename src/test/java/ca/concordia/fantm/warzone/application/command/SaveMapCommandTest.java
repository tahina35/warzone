package ca.concordia.fantm.warzone.application.command;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.exceptions.MapStorageException;
import ca.concordia.fantm.warzone.application.factory.MapStorageFactory;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.domain.service.ValidateMapService;
import java.util.Collections;
import java.util.List;

import ca.concordia.fantm.warzone.infrastructure.DominationFileMapStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit test class for {@link SaveMapCommand}. Tests the behavior of the SaveMapCommand, ensuring
 * that maps are saved correctly, exceptions are handled properly, and interactions with
 * dependencies like {@link MapStorage} and {@link GameContext} work as expected.
 */
@ExtendWith(MockitoExtension.class)
public class SaveMapCommandTest {

  /** Default constructor for SaveMapCommandTest. */
  public SaveMapCommandTest() {}

  /** Mocked instance of {@link MapStorage}. */
  @Mock private MapStorage d_mapStorageMock;

  /** Mocked instance of {@link MapStorageFactory}. */
  @Mock private MapStorageFactory d_mapStorageFactoryMock;

  /** Mocked instance of {@link GameContext}. */
  @Mock private GameContext d_gameContextMock;

  /** Mocked instance of {@link ValidateMapService}. */
  @Mock private ValidateMapService d_validateMapServiceMock;

  private SaveMapCommand d_saveMapCommand;

  /**
   * Sets up the test environment before each test execution. Initializes {@link SaveMapCommand}
   * with mock dependencies.
   */
  @BeforeEach
  void setUp() {
    d_saveMapCommand =
        new SaveMapCommand(
            List.of("world.map"),
            Collections.emptyList(),
                d_mapStorageFactoryMock,
            d_gameContextMock,
            d_validateMapServiceMock);
  }

  /**
   * Tests the constructor of {@link SaveMapCommand} with valid parameters. Ensures that no
   * exceptions are thrown during initialization.
   */
  @Test
  void testConstructor_ValidCommand() {

    assertDoesNotThrow(
        () ->
            new SaveMapCommand(
                List.of("world.map"),
                Collections.emptyList(),
                    d_mapStorageFactoryMock,
                d_gameContextMock,
                d_validateMapServiceMock));
  }

  /**
   * Tests the constructor of {@link SaveMapCommand} when invalid parameters are provided. Expects
   * an {@link IllegalArgumentException} to be thrown.
   */
  @Test
  void testConstructor_InvalidParameters() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new SaveMapCommand(
                Collections.emptyList(),
                Collections.emptyList(),
                    d_mapStorageFactoryMock,
                d_gameContextMock,
                d_validateMapServiceMock));
  }

  /**
   * Tests the constructor of {@link SaveMapCommand} when invalid options are provided. Expects an
   * {@link IllegalArgumentException} to be thrown.
   */
  @Test
  void testConstructor_InvalidOptions() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new SaveMapCommand(
                List.of("world.map"),
                List.of(mock(Option.class)),
                    d_mapStorageFactoryMock,
                d_gameContextMock,
                d_validateMapServiceMock));
  }

  /**
   * Tests the {@link SaveMapCommand#execute(GameState)} method when the map is saved successfully.
   * Ensures that the map is saved, a success message is added, and the game state remains
   * unchanged.
   *
   * @throws MapStorageException if there is an issue saving the map
   */
  @Test
  void testExecute_SuccessfulMapSave() throws MapStorageException {

    when(d_mapStorageFactoryMock.create("")).thenReturn(d_mapStorageMock);

    GameState l_currentState = mock(GameState.class);
    GameState l_newState = d_saveMapCommand.execute(l_currentState);

    verify(d_mapStorageMock).save("world.map");
    verify(d_gameContextMock).addMessage("Successfully saved map file 'world.map'.");
    assertThat(l_newState, sameInstance(l_currentState));
  }

  /**
   * Tests the {@link SaveMapCommand#execute(GameState)} method when a {@link MapStorageException}
   * occurs. Ensures that an error message is logged and the game state remains unchanged.
   *
   * @throws MapStorageException if saving the map fails
   */
  @Test
  void testExecute_MapStorageException() throws MapStorageException {
    when(d_mapStorageFactoryMock.create("")).thenReturn(d_mapStorageMock);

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
