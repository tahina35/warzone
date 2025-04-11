package ca.concordia.fantm.warzone.domain;

import ca.concordia.fantm.warzone.domain.enums.CardType;
import java.io.Serializable;
import java.util.Objects;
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
    CardType[] cardTypes = CardType.values();
    return new Card(cardTypes[l_random.nextInt(cardTypes.length)]);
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

  /**
   * Indicate if some other card is 'equal to ' this card
   *
   * @return true if both have the same name, false otherwise
   */
  public boolean equals(Object p_other) {
    if (p_other == this) {
      return true;
    }
    if (p_other == null
            || !(p_other instanceof Card)
            || getType() == null
            || ((Card) p_other).getType() == null) {
      return false;
    }
    Card l_card = (Card) p_other;
    return this.getType().equals(l_card.getType());
  }

  /**
   * Override of hashCode, based on Continent name ie continents with the same name will return the
   * same hashcode
   *
   * @return hash code of the Continent object
   */
  @Override
  public int hashCode() {
    return Objects.hash(d_cardType);
  }
}
