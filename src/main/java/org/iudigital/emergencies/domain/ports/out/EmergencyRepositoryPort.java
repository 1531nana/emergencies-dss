package org.iudigital.emergencies.domain.ports.out;

import org.iudigital.emergencies.domain.model.Emergency;
import java.util.List;

public interface EmergencyRepositoryPort {
    void save(Emergency emergency);

    Emergency findById(int id);

    List<Emergency> findAll();

    List<Emergency> findActive();

    void delete(int id);
}
