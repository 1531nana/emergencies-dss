package org.iudigital.emergencies.domain.ports.out;

import org.iudigital.emergencies.domain.model.Resource;
import org.iudigital.emergencies.domain.model.ResourceType;
import java.util.List;

public interface ResourceRepositoryPort {
    void save(Resource resource);

    Resource findById(int id);

    List<Resource> findAll();

    List<Resource> findByType(ResourceType type);
}
