package ca.concordia.fantm.warzone.domain.order;

import ca.concordia.fantm.warzone.domain.enums.CardType;

/** Interface for orders that require a card to be executed. */
public interface RequiresCard {
  /**
   * Returns the card type required to execute this order.
   *
   * @return the required CardType
   */
  CardType getRequiredCardType();
}
