package ca.concordia.fantm.warzone.domain.enums;

/** Enum representing the different types of cards in the game. */
public enum CardType {
  /** A card that halves the army units of the target country. */
  BOMB,
  /** A card that grants the player 5 reinforcement army units. */
  REINFORCEMENT,
  /** A card that triples the army count of a target territory and makes it neutral. */
  BLOCKADE,
  /** A card that allows moving any number of units between owned territories. */
  AIRLIFT,
  /** A card that prevents attacks between two players for the rest of the turn. */
  DIPLOMACY
}
