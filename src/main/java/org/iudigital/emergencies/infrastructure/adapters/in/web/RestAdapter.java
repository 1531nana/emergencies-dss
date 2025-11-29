package org.iudigital.emergencies.infrastructure.adapters.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.javalin.Javalin;
import io.javalin.json.JavalinJackson;
import org.iudigital.emergencies.application.service.EmergencyService;
import org.iudigital.emergencies.domain.model.Emergency;
import org.iudigital.emergencies.domain.ports.out.ResourceRepositoryPort;

import java.util.Map;

public class RestAdapter {

    private final EmergencyService emergencyService;
    private final ResourceRepositoryPort resourceRepository;
    private final Javalin app;

    public RestAdapter(EmergencyService emergencyService, ResourceRepositoryPort resourceRepository) {
        this.emergencyService = emergencyService;
        this.resourceRepository = resourceRepository;

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        this.app = Javalin.create(config -> {
            config.jsonMapper(new JavalinJackson(mapper, false));
            config.bundledPlugins.enableCors(cors -> {
                cors.addRule(it -> {
                    it.anyHost();
                });
            });
        });

        setupRoutes();
    }

    public void start(int port) {
        app.start(port);
    }

    public void stop() {
        app.stop();
    }

    private void setupRoutes() {
        app.get("/api/emergencies", ctx -> {
            ctx.json(emergencyService.getActiveEmergencies());
        });

        app.post("/api/emergencies", ctx -> {
            CreateEmergencyRequest request = ctx.bodyAsClass(CreateEmergencyRequest.class);

            Emergency newEmergency = new Emergency(
                    emergencyService.getEmergencyIdCounter().getAndIncrement(),
                    request.severity,
                    request.location,
                    request.description);

            emergencyService.reportEmergency(newEmergency);
            ctx.status(201).json(newEmergency);
        });

        app.get("/api/resources", ctx -> {
            ctx.json(resourceRepository.findAll());
        });

        app.post("/api/simulation/toggle", ctx -> {
            emergencyService.toggleAutoSimulation();
            ctx.json(Map.of("autoSimulationEnabled", emergencyService.isAutoSimulationEnabled()));
        });

        app.get("/api/stats", ctx -> {
            ctx.json(Map.of(
                    "totalEmergencies", emergencyService.getTotalEmergencies(),
                    "completedEmergencies", emergencyService.getCompletedEmergencies(),
                    "activeEmergencies", emergencyService.getActiveEmergencies().size(),
                    "queuedEmergencies", emergencyService.getPrioritizedQueueSize(),
                    "autoSimulationEnabled", emergencyService.isAutoSimulationEnabled()));
        });
    }

    private static class CreateEmergencyRequest {
        public org.iudigital.emergencies.domain.model.EmergencySeverity severity;
        public String location;
        public String description;
    }
}
