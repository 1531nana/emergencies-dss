package org.iudigital.emergencies.domain.ports.in;

import org.iudigital.emergencies.domain.model.Emergency;
import java.util.List;

public interface EmergencyServicePort {
    void reportEmergency(Emergency emergency) throws InterruptedException;

    List<Emergency> getActiveEmergencies();

    void startSystem();

    void stopSystem();
}
