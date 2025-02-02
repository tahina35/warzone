package ca.concordia.fantm.warzone.application.command;

import java.util.List;

public record OptionPair(String optionName, List<String> parameters) {

  @Override
  public String toString() {
    return "(" + optionName + ", " + parameters + ")";
  }
}
