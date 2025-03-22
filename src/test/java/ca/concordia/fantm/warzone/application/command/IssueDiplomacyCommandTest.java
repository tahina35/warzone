package ca.concordia.fantm.warzone.application.command;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

/** Unit tests for {@link IssueDiplomacyCommand}. */
@ExtendWith(MockitoExtension.class)
public class IssueDiplomacyCommandTest {

  /**
   * Tests that constructing IssueDiplomacyCommand with valid parameters and empty options succeeds.
   */
  @Test
  public void testConstructorWithValidParametersAndEmptyOptions() {
    List<String> l_params = List.of("TargetPlayer");
    List<Option> l_options = List.of();
    IssueDiplomacyCommand l_cmd = new IssueDiplomacyCommand(l_params, l_options);
    assertThat(l_cmd, notNullValue());
  }

  /**
   * Tests that constructing IssueDiplomacyCommand with an invalid parameter count throws an
   * exception.
   */
  @Test
  public void testConstructorWithInvalidParameterCount() {
    List<String> l_params = List.of("Player1", "Player2");
    List<Option> l_options = List.of();
    assertThrows(
        IllegalArgumentException.class, () -> new IssueDiplomacyCommand(l_params, l_options));
  }

  /** Tests that constructing IssueDiplomacyCommand with non-empty options throws an exception. */
  @Test
  public void testConstructorWithNonEmptyOptions() {
    List<String> l_params = List.of("TargetPlayer");
    Option l_option = mock(Option.class);
    List<Option> l_options = List.of(l_option);
    assertThrows(
        IllegalArgumentException.class, () -> new IssueDiplomacyCommand(l_params, l_options));
  }
}
