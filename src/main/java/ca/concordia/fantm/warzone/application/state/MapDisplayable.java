package ca.concordia.fantm.warzone.application.state;

/** Indicates that a state supports map display flag operations. */
public interface MapDisplayable {

  /** Enables the map display flag. */
  void setMapDisplayFlag();

  /**
   * Retrieves and resets the map display flag.
   *
   * @return the previous flag state.
   */
  boolean consumeMapDisplayFlag();
}
