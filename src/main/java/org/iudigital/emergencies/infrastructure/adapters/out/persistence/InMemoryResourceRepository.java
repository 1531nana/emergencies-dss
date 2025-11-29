package org.iudigital.emergencies.infrastructure.adapters.out.persistence;

import org.iudigital.emergencies.domain.model.Resource;
import org.iudigital.emergencies.domain.model.ResourceType;
import org.iudigital.emergencies.domain.ports.out.ResourceRepositoryPort;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryResourceRepository implements ResourceRepositoryPort {
    private final Map<Integer, Resource> resources = new ConcurrentHashMap<>();

    @Override
    public void save(Resource resource) {
        resources.put(resource.getId(), resource);
    }

    @Override
    public Resource findById(int id) {
        return resources.get(id);
    }

    @Override
    public List<Resource> findAll() {
        return new ArrayList<>(resources.values());
    }

    @Override
    public List<Resource> findByType(ResourceType type) {
        return resources.values().stream()
                .filter(r -> r.getType() == type)
                .collect(Collectors.toList());
    }
}
