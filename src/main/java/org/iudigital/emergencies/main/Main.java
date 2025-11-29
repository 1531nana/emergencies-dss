package org.iudigital.emergencies.main;

import org.iudigital.emergencies.application.service.EmergencyService;
import org.iudigital.emergencies.domain.model.Resource;
import org.iudigital.emergencies.domain.model.ResourceType;
import org.iudigital.emergencies.domain.ports.out.EmergencyRepositoryPort;
import org.iudigital.emergencies.domain.ports.out.ResourceRepositoryPort;
import org.iudigital.emergencies.infrastructure.adapters.in.console.ConsoleAdapter;
import org.iudigital.emergencies.infrastructure.adapters.in.web.RestAdapter;
import org.iudigital.emergencies.infrastructure.adapters.out.persistence.InMemoryEmergencyRepository;
import org.iudigital.emergencies.infrastructure.adapters.out.persistence.InMemoryResourceRepository;

public class Main {

    private static final int NUM_AMBULANCES = 5;
    private static final int NUM_MEDICAL_TEAMS = 7;

    public static void main(String[] args) {

        System.out.println("Iniciando Sistema de Gestión de Emergencias Médicas...");

        // 1. Initialize Adapters (Repositories)
        EmergencyRepositoryPort emergencyRepository = new InMemoryEmergencyRepository();
        ResourceRepositoryPort resourceRepository = new InMemoryResourceRepository();

        // 2. Initialize Resources
        initializeResources(resourceRepository);

        // 3. Initialize Application Service
        EmergencyService emergencyService = new EmergencyService(emergencyRepository, resourceRepository);

        // 4. Initialize Driving Adapters (Console & Web)
        ConsoleAdapter consoleAdapter = new ConsoleAdapter(emergencyService, resourceRepository);
        RestAdapter restAdapter = new RestAdapter(emergencyService, resourceRepository);

        // 5. Start System
        emergencyService.startSystem();
        restAdapter.start(8080);
        consoleAdapter.start();
    }

    private static void initializeResources(ResourceRepositoryPort resourceRepository) {
        for (int i = 1; i <= NUM_AMBULANCES; i++) {
            resourceRepository.save(new Resource(i, ResourceType.AMBULANCE, "Ambulancia " + i));
        }

        for (int i = NUM_AMBULANCES + 1; i <= NUM_AMBULANCES + NUM_MEDICAL_TEAMS; i++) {
            resourceRepository
                    .save(new Resource(i, ResourceType.MEDICAL_TEAM, "Equipo Médico " + (i - NUM_AMBULANCES)));
        }
    }
}