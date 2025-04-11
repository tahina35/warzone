package ca.concordia.fantm.warzone.domain;

import ca.concordia.fantm.warzone.domain.enums.CardType;
import java.io.Serializable;
import java.util.Random;

/** Represents a card in the game. */
public class Card implements Serializable {
  /** Type of the card */
  private final CardType d_cardType;

  /**
   * Constructs a new card with the specified type.
   *
   * @param p_cardType The type of the card.
   */
  public Card(CardType p_cardType) {
    this.d_cardType = p_cardType;
  }

  /**
   * Creates a card with a randomly selected type.
   *
   * @return A new {@code Card} instance with a random {@code CardType}.
   */
  public static Card random() {
    Random l_random = new Random();
    CardType[] l_cardTypes = CardType.values();
    return new Card(l_cardTypes[l_random.nextInt(l_cardTypes.length)]);
  }

  /**
   * Gets the type of this card.
   *
   * @return The card type.
   */
  public CardType getType() {
    return d_cardType;
  }

  /**
   * Returns a string representation of the card.
   *
   * @return a string representation of the card
   */
  @Override
  public String toString() {
    return "|" + d_cardType + "|";
  }
}
