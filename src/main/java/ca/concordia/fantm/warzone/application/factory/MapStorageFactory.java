package ca.concordia.fantm.warzone.application.factory;

import ca.concordia.fantm.warzone.application.storage.MapStorage;

/** A factory interface for creating instances of {@link MapStorage}. */
public interface MapStorageFactory {

  /**
   * Creates a new instance of {@link MapStorage} based on the specified format.
   *
   * @param format The format of the map storage ("domination" or "conquest").
   * @return A new instance of {@link MapStorage}.
   */
  MapStorage create(String format);
}
