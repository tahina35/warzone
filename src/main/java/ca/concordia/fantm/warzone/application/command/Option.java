package ca.concordia.fantm.warzone.application.command;

import java.util.List;

/** Represents an option with a name and a list of parameters. */
public class Option {

  private final String d_optionName;
  private final List<String> d_parameters;

  /**
   * Constructs an Option with the specified name and parameters.
   *
   * @param p_optionName the name of the option
   * @param p_parameters the list of parameters associated with the option
   */
  public Option(String p_optionName, List<String> p_parameters) {
    this.d_optionName = p_optionName;
    this.d_parameters = p_parameters;
  }

  /**
   * Returns the name of the option.
   *
   * @return the option name
   */
  public String getOptionName() {
    return d_optionName;
  }

  /**
   * Returns the list of parameters associated with the option.
   *
   * @return the list of parameters
   */
  public List<String> getParameters() {
    return d_parameters;
  }

  /**
   * Returns a string representation of the option.
   *
   * @return a string in the format "(optionName, parameters)"
   */
  @Override
  public String toString() {
    return "(" + d_optionName + ", " + d_parameters + ")";
  }
}
