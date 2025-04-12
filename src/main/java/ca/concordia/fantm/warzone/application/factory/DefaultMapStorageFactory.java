package ca.concordia.fantm.warzone.application.factory;

import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.infrastructure.ConquestFileReaderAdapter;
import ca.concordia.fantm.warzone.infrastructure.DominationFileMapStorage;

/** A factory class for creating instances of {@link MapStorage}. */
public class DefaultMapStorageFactory implements MapStorageFactory {

  /** Constructs a new instance of {@link DefaultMapStorageFactory}. */
  public DefaultMapStorageFactory() {}

  /**
   * Creates a new instance of {@link MapStorage} based on the specified format. If the format is
   * empty or "domination", a new instance of {@link DominationFileMapStorage} is created. else if
   * the format is "conquest", a new instance of {@link ConquestFileReaderAdapter} is created.
   */
  @Override
  public MapStorage create(String format) {
    if (format.isEmpty() || "domination".equalsIgnoreCase(format)) {
      return new DominationFileMapStorage();
    } else if ("conquest".equalsIgnoreCase(format)) {
      return new ConquestFileReaderAdapter();
    }
    throw new IllegalArgumentException("Unknown format: " + format);
  }
}
