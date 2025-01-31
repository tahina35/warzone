package ca.concordia.fantm.warzone.domain;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CommandServiceTest {
    private CommandService commandService;

    @BeforeEach
    public void setUp() {
        commandService = new CommandService();
    }

    @Test
    public void testParseCommand_ValidCommand() throws InvalidCommandException {
        String input = "echo hello";
        Command command = commandService.parseCommand(input);

        assertThat(command, is(notNullValue()));
        assertThat(command.getCommandType(), is(CommandType.ECHO));
    }

    @Test
    public void testParseCommand_InvalidCommand() {
        assertThrows(InvalidCommandException.class, () -> commandService.parseCommand("attack"));
    }

    @Test
    public void testExecute_AddsCommandToHistory() throws InvalidCommandException {
        Command command = new Command("echo hello");
        commandService.execute(command);

        List<Command> history = commandService.getCommandHistory();
        assertThat(history, hasSize(1));
        assertThat(history, contains(command));
    }

    @Test
    public void testGetCommandHistory_ReturnsUnmodifiableList() throws InvalidCommandException {
        Command command = new Command("echo hello");
        commandService.execute(command);

        List<Command> history = commandService.getCommandHistory();
        assertThat(history, is(notNullValue()));
        assertThat(history, hasSize(1));

        // Verify the list is unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> history.add(new Command("echo bye")));
    }
}