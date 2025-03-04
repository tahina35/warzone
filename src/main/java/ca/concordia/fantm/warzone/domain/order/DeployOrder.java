package ca.concordia.fantm.warzone.domain.order;

import ca.concordia.fantm.warzone.domain.Country;

/**
 * Represents an order to deploy reinforcements to a specific country.
 *
 * <p>This order specifies a target country and the number of reinforcements to deploy.
 */
public class DeployOrder implements Order {

  /** The target country for the deployment. */
  private final Country d_country;

  /** The number of reinforcements to deploy. */
  private final int d_numReinforcements;

  /**
   * Constructs a new DeployOrder with the specified country and number of reinforcements.
   *
   * @param p_country the country where reinforcements will be deployed.
   * @param p_numReinforcements the number of reinforcements to deploy.
   */
  public DeployOrder(Country p_country, int p_numReinforcements) {
    this.d_country = p_country;
    this.d_numReinforcements = p_numReinforcements;
  }

  /**
   * Retrieves the number of reinforcements to deploy.
   *
   * @return the number of reinforcements.
   */
  public int getNumReinforcements() {
    return d_numReinforcements;
  }

  /**
   * Provides a brief summary of the deploy order.
   *
   * @return a string summarizing the deploy order including the number of reinforcements and the
   *     name of the target country.
   */
  @Override
  public String getSummary() {
    return "Deploy "
        + d_numReinforcements
        + (d_numReinforcements == 1 ? " reinforcement" : " reinforcements")
        + " to ["
        + d_country.getName()
        + "]";
  }
}
