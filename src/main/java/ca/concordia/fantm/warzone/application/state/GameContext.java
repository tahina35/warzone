package ca.concordia.fantm.warzone.application.state;

import java.util.ArrayList;
import java.util.List;

public class GameContext {
  private static final GameContext INSTANCE = new GameContext();

  public static GameContext getInstance() {
    return INSTANCE;
  }

  private final List<String> messages = new ArrayList<>();
  private final List<String> errors = new ArrayList<>();

  public void addMessage(String p_message) {
    messages.add(p_message);
  }

  public List<String> consumeMessages() {
    List<String> messages = new ArrayList<>(this.messages);
    this.messages.clear();
    return messages;
  }

  public void addError(String p_error) {
    errors.add(p_error);
  }

  public List<String> consumeErrors() {
    List<String> errors = new ArrayList<>(this.errors);
    this.errors.clear();
    return errors;
  }
}
