package ca.concordia.fantm.warzone.application.command;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for validating the constructor of the {@link IssueDeployCommand} class.
 *
 * <p>This test suite verifies that the constructor performs proper validation on the input
 * parameters and options. It ensures that any invalid inputs result in an appropriate {@link
 * IllegalArgumentException}.
 */
public class IssueDeployCommandTest {

  /** Default constructor for IssueDeployCommandTest. */
  public IssueDeployCommandTest() {}

  /**
   * Tests that constructing an IssueDeployCommand with valid parameters and an empty options list
   * succeeds.
   */
  @Test
  public void testConstructorWithValidParametersAndOptions() {
    List<String> l_parameters = List.of("CountryA", "5");
    List<Option> l_options = List.of(); // empty options list
    // Expect no exception to be thrown.
    new IssueDeployCommand(l_parameters, l_options);
  }

  /**
   * Tests that constructing an IssueDeployCommand with an incorrect number of parameters throws an
   * exception.
   *
   * <p>The command expects exactly two parameters. Providing a single parameter should result in an
   * error.
   */
  @Test
  public void testConstructorWithInvalidParameterCount() {
    List<String> l_parameters = List.of("CountryA"); // only one parameter provided
    List<Option> l_options = List.of();

    assertThrows(
        IllegalArgumentException.class,
        () -> {
          new IssueDeployCommand(l_parameters, l_options);
        });
  }

  /**
   * Tests that constructing an IssueDeployCommand with a non-numeric reinforcement parameter throws
   * an exception.
   *
   * <p>The second parameter must be a valid integer. A non-numeric value should cause a validation
   * failure.
   */
  @Test
  public void testConstructorWithNonNumericReinforcement() {
    List<String> l_parameters = List.of("CountryA", "NotANumber");
    List<Option> l_options = List.of();

    assertThrows(
        IllegalArgumentException.class,
        () -> {
          new IssueDeployCommand(l_parameters, l_options);
        });
  }

  /**
   * Tests that constructing an IssueDeployCommand with non-empty options throws an exception.
   *
   * <p>The deploy command does not accept any options; providing any should result in a validation
   * error.
   */
  @Test
  public void testConstructorWithNonEmptyOptions() {
    List<String> l_parameters = List.of("CountryA", "5");

    Option l_mockOption = mock(Option.class);
    List<Option> l_options = List.of(l_mockOption);

    assertThrows(
        IllegalArgumentException.class,
        () -> {
          new IssueDeployCommand(l_parameters, l_options);
        });
  }
}
