package ca.concordia.fantm.warzone.application.logger;

import java.util.List;

public interface LogObserver {

    void update(List<String> p_messages);
}
