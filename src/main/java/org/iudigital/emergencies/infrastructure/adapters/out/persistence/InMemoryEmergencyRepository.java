package org.iudigital.emergencies.infrastructure.adapters.out.persistence;

import org.iudigital.emergencies.domain.model.Emergency;
import org.iudigital.emergencies.domain.ports.out.EmergencyRepositoryPort;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryEmergencyRepository implements EmergencyRepositoryPort {
    private final Map<Integer, Emergency> emergencies = new ConcurrentHashMap<>();

    @Override
    public void save(Emergency emergency) {
        emergencies.put(emergency.getId(), emergency);
    }

    @Override
    public Emergency findById(int id) {
        return emergencies.get(id);
    }

    @Override
    public List<Emergency> findAll() {
        return new ArrayList<>(emergencies.values());
    }

    @Override
    public List<Emergency> findActive() {
        return new ArrayList<>(emergencies.values());
    }

    @Override
    public void delete(int id) {
        emergencies.remove(id);
    }
}
