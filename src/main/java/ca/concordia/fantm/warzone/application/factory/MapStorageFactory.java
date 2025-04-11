package ca.concordia.fantm.warzone.application.factory;

import ca.concordia.fantm.warzone.application.storage.MapStorage;

public interface MapStorageFactory {
    MapStorage create(String format);
}
