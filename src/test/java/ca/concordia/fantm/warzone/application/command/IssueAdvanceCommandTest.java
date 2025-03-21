package ca.concordia.fantm.warzone.application.command;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the {@link IssueAdvanceCommand} class.
 *
 * <p>This test suite verifies that the constructor performs proper validation on the input
 * parameters and options, and that the execute method behaves as expected.
 */
public class IssueAdvanceCommandTest {

  /**
   * Tests that constructing an IssueAdvanceCommand with valid parameters and an empty options list
   * succeeds.
   */
  @Test
  public void testConstructorWithValidParametersAndOptions() {
    List<String> l_parameters = List.of("SourceCountry", "DestinationCountry", "3");
    List<Option> l_options = List.of(); // empty options list
    new IssueAdvanceCommand(l_parameters, l_options);
  }

  /**
   * Tests that constructing an IssueAdvanceCommand with an incorrect number of parameters throws an
   * exception.
   *
   * <p>The command expects exactly three parameters.
   */
  @Test
  public void testConstructorWithInvalidParameterCount() {
    List<String> l_parameters =
        List.of("SourceCountry", "DestinationCountry"); // only two parameters provided
    List<Option> l_options = List.of();
    assertThrows(
        IllegalArgumentException.class, () -> new IssueAdvanceCommand(l_parameters, l_options));
  }

  /**
   * Tests that constructing an IssueAdvanceCommand with a non-numeric armies parameter throws an
   * exception.
   *
   * <p>The third parameter must be a valid integer.
   */
  @Test
  public void testConstructorWithNonNumericArmies() {
    List<String> l_parameters = List.of("SourceCountry", "DestinationCountry", "NotANumber");
    List<Option> l_options = List.of();
    assertThrows(
        IllegalArgumentException.class, () -> new IssueAdvanceCommand(l_parameters, l_options));
  }

  /**
   * Tests that constructing an IssueAdvanceCommand with non-empty options throws an exception.
   *
   * <p>The advance command does not accept any options.
   */
  @Test
  public void testConstructorWithNonEmptyOptions() {
    List<String> l_parameters = List.of("SourceCountry", "DestinationCountry", "3");
    Option l_mockOption = mock(Option.class);
    List<Option> l_options = List.of(l_mockOption);
    assertThrows(
        IllegalArgumentException.class, () -> new IssueAdvanceCommand(l_parameters, l_options));
  }
}
