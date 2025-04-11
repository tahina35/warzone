package ca.concordia.fantm.warzone.application.factory;

import ca.concordia.fantm.warzone.application.storage.MapStorage;
import ca.concordia.fantm.warzone.infrastructure.ConquestFileMapReader;
import ca.concordia.fantm.warzone.infrastructure.ConquestFileReaderAdapter;
import ca.concordia.fantm.warzone.infrastructure.DominationFileMapStorage;

public class DefaultMapStorageFactory implements MapStorageFactory {
    @Override
    public MapStorage create(String format) {
        if (format.isEmpty() || "domination".equalsIgnoreCase(format)) {
            return new DominationFileMapStorage();
        } else if ("conquest".equalsIgnoreCase(format)) {
            return new ConquestFileReaderAdapter(new ConquestFileMapReader());
        }
        throw new IllegalArgumentException("Unknown format: " + format);
    }
}
