package ca.concordia.fantm.warzone.domain.order;

import ca.concordia.fantm.warzone.domain.Country;
import ca.concordia.fantm.warzone.domain.Player;
import ca.concordia.fantm.warzone.domain.enums.CardType;
import ca.concordia.fantm.warzone.domain.exceptions.OrderException;
import ca.concordia.fantm.warzone.domain.service.ExecuteOrderService;
import java.util.List;

public class BombOrder implements Order, RequiresCard {
  private final Player d_player;
  private final Country d_targetCountry;
  private final ExecuteOrderService d_executeOrderService;

  public BombOrder(Player p_player, Country p_targetCountry) {
    this(p_player, p_targetCountry, new ExecuteOrderService());
  }

  public BombOrder(
      Player p_player, Country p_targetCountry, ExecuteOrderService p_executeOrderService) {
    if (p_player == null || p_targetCountry == null) {
      throw new IllegalArgumentException("Player or target country cannot be null");
    }
    this.d_player = p_player;
    this.d_targetCountry = p_targetCountry;
    this.d_executeOrderService = p_executeOrderService;
  }

  @Override
  public String getSummary() {
    return "Bomb target country: " + d_targetCountry.getName() + ".";
  }

  @Override
  public List<String> execute() throws OrderException {
    return d_executeOrderService.executeBomb(d_player, d_targetCountry);
  }

  @Override
  public CardType getRequiredCardType() {
    return CardType.BOMB;
  }
}
