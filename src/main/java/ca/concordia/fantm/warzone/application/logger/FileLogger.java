package ca.concordia.fantm.warzone.application.logger;

import ca.concordia.fantm.warzone.application.context.GameContext;

import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class FileLogger implements LogObserver {

    /**
     * String representing the path to access the logs in the game. This is a relative path from the
     * user's home directory.
     */
    public static final String BASE_FOLDER = "FANTM/Warzone/logs";

    /**
     * an instance of {@link GameContext}.
     */
    private static GameContext d_gameContext;

    /**
     * Path to the log file.
     */
    private String d_filePath;

    public FileLogger() {
        d_gameContext = GameContext.getInstance();
        String l_timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH-mm-ss"));
        String l_fileName = "session-" + l_timestamp + ".log";
        d_filePath = String.join("/", System.getProperty("user.home"), BASE_FOLDER, l_fileName);

        try {
            // Ensure the directory exists before attempting to read/write the file.
            Files.createDirectories(Path.of(d_filePath).getParent());
        } catch (IOException e) {
            d_gameContext.addMessage("Failed to create log file.");
        }
    }

    @Override
    public void update(List<String> p_entries) {
        try (PrintWriter writer = new PrintWriter(new FileOutputStream(d_filePath, true))) {
            String l_timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));

            for (String p_entry : p_entries) {
                if(p_entry.equals(System.lineSeparator())) {
                    writer.println();
                } else {
                    writer.println(String.format("[%s] %s", l_timestamp, p_entry));
                }
            }

        } catch (IOException l_exception) {
            d_gameContext.addMessage("Failed to write to log file.");
        }
    }

}
