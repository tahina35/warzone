package ca.concordia.fantm.warzone.application.command;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ca.concordia.fantm.warzone.application.context.GameContext;
import ca.concordia.fantm.warzone.application.state.AssignReinforcementsState;
import ca.concordia.fantm.warzone.application.state.GameState;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.exceptions.GameplayException;
import ca.concordia.fantm.warzone.domain.service.GameplayService;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link AssignCountriesCommand}. Ensures that the command behaves correctly under
 * various scenarios.
 */
@ExtendWith(MockitoExtension.class)
public class AssignCountriesCommandTest {

  /** Default constructor for AssignCountriesCommandTest. */
  public AssignCountriesCommandTest() {}

  /** Mocked instance of {@link GameContext}. */
  @Mock private GameContext d_gameContextMock;

  /** Mocked instance of {@link GameplayService}. */
  @Mock private GameplayService d_gameplayServiceMock;

  /** Base instance of {@link AssignCountriesCommand}. */
  private AssignCountriesCommand d_assignCountriesCommand;

  /** Sets up a valid assign countries command to be used in tests */
  @BeforeEach
  void setUp() {
    d_assignCountriesCommand =
        new AssignCountriesCommand(
            AssignCountriesCommand.COMMAND_NAME,
            Collections.emptyList(),
            Collections.emptyList(),
            d_gameContextMock,
            d_gameplayServiceMock);
  }

  /** Tests that the constructor throws an exception when an invalid command name is used. */
  @Test
  void constructor_ShouldThrowException_WhenCommandNameIsInvalid() {
    Exception exception =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                new AssignCountriesCommand(
                    "invalid",
                    Collections.emptyList(),
                    List.of(new Option("add", List.of("name"))),
                    d_gameContextMock,
                    d_gameplayServiceMock));
    assertThat(
        exception.getMessage(),
        is(
            "Invalid command name: 'invalid'. Expected command name is '"
                + AssignCountriesCommand.COMMAND_NAME
                + "'."));
  }

  /** Tests that validateParameters throws an exception when parameters are provided. */
  @Test
  void validateParameters_ShouldThrowException_WhenParametersAreProvided() {
    Exception l_exception =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                new AssignCountriesCommand(
                    AssignCountriesCommand.COMMAND_NAME,
                    List.of("wrongParameter"),
                    List.of(),
                    d_gameContextMock,
                    d_gameplayServiceMock));
    assertThat(
        l_exception.getMessage(),
        is(
            "The 'assigncountries' command does not accept parameters. Provided parameters: "
                + List.of("wrongParameter")));
  }

  /** Tests that validateOptions throws an exception when options are provided. */
  @Test
  void validateOptions_ShouldThrowException_WhenOptionsAreProvided() {
    Exception exception =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                d_assignCountriesCommand.validateOptions(
                    List.of(new Option("test", List.of("option1")))));
    assertTrue(exception.getMessage().contains("does not accept options"));
  }

  /** Tests the execute method when the gameplay service assigns countries successfully. */
  @Test
  void execute_ShouldReturnNewState_WhenCountriesAssignedSuccessfully() {
    Player l_mockPlayer = mock(Player.class);
    Country l_mockCountry = mock(Country.class);

    when(l_mockPlayer.getName()).thenReturn("Player1");
    when(l_mockPlayer.getCountries()).thenReturn(Set.of(l_mockCountry));
    when(l_mockCountry.getName()).thenReturn("Country1");
    try {
      when(d_gameplayServiceMock.assignCountries()).thenReturn(List.of(l_mockPlayer));
      GameState l_newState = d_assignCountriesCommand.execute(mock(GameState.class));
      assertTrue(l_newState instanceof AssignReinforcementsState);
    } catch (GameplayException l_gameplayException) {
      Assertions.fail(
          "Test failed because an unexpected GameplayException was thrown: "
              + l_gameplayException.getMessage());
    }
  }

  /**
   * Tests that execute catches a GameplayException and returns the current state without
   * modification.
   */
  @Test
  void execute_ShouldReturnCurrentState_WhenGameplayExceptionOccurs() {
    try {
      GameState l_mockState = mock(GameState.class);

      when(d_gameplayServiceMock.assignCountries())
          .thenThrow(new GameplayException("Error assigning countries"));

      GameState resultState = d_assignCountriesCommand.execute(l_mockState);
      Assertions.assertEquals(l_mockState, resultState);

      Mockito.verify(d_gameContextMock).addError("Error assigning countries");
    } catch (GameplayException l_gameplayException) {
      Assertions.fail(
          "Test failed because an unexpected GameplayException was thrown: "
              + l_gameplayException.getMessage());
    }
  }
}
