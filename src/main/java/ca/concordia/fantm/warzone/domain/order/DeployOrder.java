package ca.concordia.fantm.warzone.domain.order;

import ca.concordia.fantm.warzone.domain.Continent;
import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import ca.concordia.fantm.warzone.domain.service.ExecuteOrderService;
import ca.concordia.fantm.warzone.domain.service.IssueOrderService;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents an order to deploy reinforcements to a specific country.
 *
 * <p>This order specifies a target country and the number of reinforcements to deploy.
 */
public class DeployOrder extends AbstractOrder{

  /** The target country for the deployment. */
  private final Country d_country;

  /** The number of reinforcements to deploy. */
  private final int d_numReinforcements;

  /** The player issuing the order. */
  private final Player d_player;

  /**
   * Service responsible for executing various game orders, such as deploying and advancing armies.
   */
  private final ExecuteOrderService d_executeOrderService;

  /**
   * Creates a DeployOrder with a new instance of {@link ExecuteOrderService}.
   *
   * @param p_player The player issuing the order.
   * @param p_country The country receiving reinforcements.
   * @param p_numReinforcements The number of reinforcements to deploy.
   */
  public DeployOrder(Player p_player, Country p_country, int p_numReinforcements) {
    this(p_player, p_country, p_numReinforcements, new ExecuteOrderService());
  }

  /**
   * Creates a DeployOrder with a specified {@link ExecuteOrderService}.
   *
   * @param p_player The player issuing the order.
   * @param p_country The country receiving reinforcements.
   * @param p_numReinforcements The number of reinforcements to deploy.
   * @param p_executeOrderService The execute order service handling the deployment.
   */
  public DeployOrder(
      Player p_player,
      Country p_country,
      int p_numReinforcements,
      ExecuteOrderService p_executeOrderService) {
    super();

    this.d_country = p_country;
    this.d_numReinforcements = p_numReinforcements;
    this.d_player = p_player;
    this.d_executeOrderService = p_executeOrderService;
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

  /**
   * Executes the deployment order by calling the {@link IssueOrderService} and returns a formatted
   * UI message.
   *
   * @return A message indicating that the specified player successfully deployed reinforcements.
   * @throws OrderException If the deployment cannot be executed.
   */
  public List<String> execute() throws OrderException {
    d_executeOrderService.executeDeploy(this.d_player, this.d_country, this.d_numReinforcements);
    String l_reinforcementText =
        (this.d_numReinforcements == 1) ? "reinforcement" : "reinforcements";
    return Collections.singletonList(
        String.format(
            "%s deployed %d %s to [%s].",
            this.d_player.getName(),
            this.d_numReinforcements,
            l_reinforcementText,
            this.d_country.getName()));
  }


}
