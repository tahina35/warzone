package ca.concordia.fantm.warzone.domain;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CommandServiceTest {

    private CommandService d_commandService;

    @BeforeEach
    public void setUp() {
        d_commandService = new CommandService();
    }

    @Test
    public void testParseCommand_ValidCommand() throws InvalidCommandException {
        String l_input = "echo hello";
        Command l_command = d_commandService.parseCommand(l_input);

        assertThat(l_command, is(notNullValue()));
        assertThat(l_command.getCommandType(), is(CommandType.ECHO));
    }

    @Test
    public void testParseCommand_InvalidCommand() {
        assertThrows(InvalidCommandException.class, () -> d_commandService.parseCommand("attack"));
    }

    @Test
    public void testExecute_AddsCommandToHistory() throws InvalidCommandException {
        Command l_command = new Command("echo hello");
        d_commandService.execute(l_command);

        List<Command> l_history = d_commandService.getCommandHistory();
        assertThat(l_history, hasSize(1));
        assertThat(l_history, contains(l_command));
    }

    @Test
    public void testGetCommandHistory_ReturnsUnmodifiableList() throws InvalidCommandException {
        Command l_command = new Command("echo hello");
        d_commandService.execute(l_command);

        List<Command> l_history = d_commandService.getCommandHistory();
        assertThat(l_history, is(notNullValue()));
        assertThat(l_history, hasSize(1));

        // Verify the list is unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> l_history.add(new Command("echo bye")));
    }
}