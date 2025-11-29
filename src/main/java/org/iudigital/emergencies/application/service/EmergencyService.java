package org.iudigital.emergencies.application.service;

import org.iudigital.emergencies.domain.model.*;
import org.iudigital.emergencies.domain.ports.in.EmergencyServicePort;
import org.iudigital.emergencies.domain.ports.out.EmergencyRepositoryPort;
import org.iudigital.emergencies.domain.ports.out.ResourceRepositoryPort;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class EmergencyService implements EmergencyServicePort {

    private static final int NUM_OPERATORS = 3;
    private static final int NUM_DISPATCHERS = 2;

    private final EmergencyRepositoryPort emergencyRepository;
    private final ResourceRepositoryPort resourceRepository;

    private final AtomicInteger totalEmergencies = new AtomicInteger(0);
    private final AtomicInteger completedEmergencies = new AtomicInteger(0);

    // Queues for processing
    private final BlockingQueue<Emergency> incomingCalls = new LinkedBlockingQueue<>();
    private final PriorityBlockingQueue<Emergency> prioritizedCalls = new PriorityBlockingQueue<>();

    private final ExecutorService operatorPool;
    private final ExecutorService dispatcherPool;
    private final ScheduledExecutorService monitoringService;

    private volatile boolean autoSimulationEnabled = false;
    private Thread simulatorThread;
    private final AtomicInteger emergencyIdCounter = new AtomicInteger(1);

    public EmergencyService(EmergencyRepositoryPort emergencyRepository, ResourceRepositoryPort resourceRepository) {
        this.emergencyRepository = emergencyRepository;
        this.resourceRepository = resourceRepository;
        this.operatorPool = Executors.newFixedThreadPool(NUM_OPERATORS);
        this.dispatcherPool = Executors.newFixedThreadPool(NUM_DISPATCHERS);
        this.monitoringService = Executors.newScheduledThreadPool(1);
    }

    @Override
    public void reportEmergency(Emergency emergency) throws InterruptedException {
        incomingCalls.put(emergency);
        totalEmergencies.incrementAndGet();
        emergencyRepository.save(emergency);
        log("Nueva emergencia MANUAL recibida: " + emergency);
    }

    @Override
    public List<Emergency> getActiveEmergencies() {
        return emergencyRepository.findActive();
    }

    @Override
    public void startSystem() {
        for (int i = 0; i < NUM_OPERATORS; i++) {
            operatorPool.submit(new EmergencyOperator(i + 1));
        }

        for (int i = 0; i < NUM_DISPATCHERS; i++) {
            dispatcherPool.submit(new EmergencyDispatcher(i + 1));
        }
    }

    @Override
    public void stopSystem() {
        System.out.println("Cerrando sistema de emergencias...");
        autoSimulationEnabled = false;
        operatorPool.shutdown();
        dispatcherPool.shutdown();
        monitoringService.shutdown();
        if (simulatorThread != null) {
            simulatorThread.interrupt();
        }
        System.out.println("Sistema cerrado exitosamente.");
    }

    public void toggleAutoSimulation() {
        if (autoSimulationEnabled) {
            stopEmergencySimulator();
            System.out.println("✓ Simulación automática DESACTIVADA");
        } else {
            startEmergencySimulator();
            System.out.println("✓ Simulación automática ACTIVADA");
        }
    }

    public boolean isAutoSimulationEnabled() {
        return autoSimulationEnabled;
    }

    public int getTotalEmergencies() {
        return totalEmergencies.get();
    }

    public int getCompletedEmergencies() {
        return completedEmergencies.get();
    }

    public int getPrioritizedQueueSize() {
        return prioritizedCalls.size();
    }

    private void startEmergencySimulator() {
        if (autoSimulationEnabled)
            return;

        autoSimulationEnabled = true;
        simulatorThread = new Thread(() -> {
            Random random = new Random();
            String[] locations = { "Centro", "Norte", "Sur", "Este", "Oeste", "Noreste", "Sureste", "Noroeste",
                    "Suroeste" };
            String[] descriptions = {
                    "Accidente de tráfico", "Infarto", "Caída", "Incendio", "Parto prematuro",
                    "Intoxicación", "Herida por arma blanca", "Crisis respiratoria", "Desmayo", "Quemadura"
            };

            try {
                while (autoSimulationEnabled && !Thread.currentThread().isInterrupted()) {
                    EmergencySeverity severity = EmergencySeverity.values()[random
                            .nextInt(EmergencySeverity.values().length)];
                    String location = locations[random.nextInt(locations.length)];
                    String description = descriptions[random.nextInt(descriptions.length)];

                    Emergency emergency = new Emergency(
                            emergencyIdCounter.getAndIncrement(),
                            severity,
                            location,
                            description);

                    incomingCalls.put(emergency);
                    totalEmergencies.incrementAndGet();
                    emergencyRepository.save(emergency); // Save to repo

                    log("Nueva emergencia AUTOMÁTICA recibida: " + emergency);
                    Thread.sleep(3000 + random.nextInt(12000));
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        simulatorThread.setDaemon(true);
        simulatorThread.start();
    }

    private void stopEmergencySimulator() {
        autoSimulationEnabled = false;
        if (simulatorThread != null) {
            simulatorThread.interrupt();
        }
    }

    private void log(String message) {
        System.out.println("[" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + "] " + message);
    }

    // Inner classes for processing

    private class EmergencyOperator implements Runnable {
        private final int operatorId;

        public EmergencyOperator(int operatorId) {
            this.operatorId = operatorId;
        }

        @Override
        public void run() {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    Emergency emergency = incomingCalls.take();
                    log("Operador " + operatorId + " procesando emergencia ID: " + emergency.getId());
                    Thread.sleep(1000 + new Random().nextInt(2000));
                    emergency.setStatus(EmergencyStatus.TRIAGED);
                    prioritizedCalls.put(emergency);
                    log("Operador " + operatorId + " completó el triage de emergencia ID: " + emergency.getId() +
                            " | Severidad: " + emergency.getSeverity());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private class EmergencyDispatcher implements Runnable {
        private final int dispatcherId;

        public EmergencyDispatcher(int dispatcherId) {
            this.dispatcherId = dispatcherId;
        }

        @Override
        public void run() {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    Emergency emergency = prioritizedCalls.take();
                    log("Despachador " + dispatcherId + " gestionando emergencia ID: " + emergency.getId());

                    Resource ambulance = findAvailableResource(ResourceType.AMBULANCE);
                    Resource medicalTeam = findAvailableResource(ResourceType.MEDICAL_TEAM);

                    if (ambulance == null || medicalTeam == null) {
                        // Rollback reservation if one was found but not the other
                        if (ambulance != null) {
                            ambulance.setStatus(ResourceStatus.AVAILABLE);
                        }
                        if (medicalTeam != null) {
                            medicalTeam.setStatus(ResourceStatus.AVAILABLE);
                        }

                        log("Recursos insuficientes. Poniendo emergencia ID: " + emergency.getId()
                                + " de nuevo en cola");
                        emergency.incrementWaitTime();
                        prioritizedCalls.put(emergency);
                        Thread.sleep(1000);
                        continue;
                    }

                    synchronized (emergency) {
                        ambulance.setStatus(ResourceStatus.EN_ROUTE);
                        medicalTeam.setStatus(ResourceStatus.EN_ROUTE);
                        emergency.setStatus(EmergencyStatus.RESOURCES_ASSIGNED);
                        emergency.assignResources(ambulance.getId(), medicalTeam.getId());
                        // Update in repo? The objects are references, so they update in memory.
                        // If using a real DB, we would need to save() here.
                        emergencyRepository.save(emergency);
                        resourceRepository.save(ambulance);
                        resourceRepository.save(medicalTeam);
                    }

                    log("Despachador " + dispatcherId + " asignó recursos a emergencia ID: " + emergency.getId() +
                            " | Ambulancia: " + ambulance.getName() +
                            " | Equipo Médico: " + medicalTeam.getName());

                    startEmergencyAttention(emergency, ambulance, medicalTeam);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private Resource findAvailableResource(ResourceType type) {
        // This logic was in the system, now we use the repository
        List<Resource> resources = resourceRepository.findByType(type);
        for (Resource resource : resources) {
            if (resource.getStatus() == ResourceStatus.AVAILABLE) {
                if (resource.trySetStatus(ResourceStatus.AVAILABLE, ResourceStatus.RESERVED)) {
                    return resource;
                }
            }
        }
        return null;
    }

    private void startEmergencyAttention(Emergency emergency, Resource ambulance, Resource medicalTeam) {
        Thread attentionThread = new Thread(() -> {
            try {
                int travelTime = 2000 + new Random().nextInt(5000);
                Thread.sleep(travelTime);

                synchronized (emergency) {
                    ambulance.setStatus(ResourceStatus.BUSY);
                    medicalTeam.setStatus(ResourceStatus.BUSY);
                    emergency.setStatus(EmergencyStatus.IN_PROGRESS);
                }

                log("Recursos llegaron al lugar de emergencia ID: " + emergency.getId() +
                        " | Ubicación: " + emergency.getLocation());

                int attentionTime;
                switch (emergency.getSeverity()) {
                    case CRITICAL:
                        attentionTime = 4000 + new Random().nextInt(3000);
                        break;
                    case SERIOUS:
                        attentionTime = 3000 + new Random().nextInt(3000);
                        break;
                    case MODERATE:
                        attentionTime = 2000 + new Random().nextInt(3000);
                        break;
                    default:
                        attentionTime = 1000 + new Random().nextInt(2000);
                }
                Thread.sleep(attentionTime);

                if (emergency.getSeverity() == EmergencySeverity.CRITICAL ||
                        emergency.getSeverity() == EmergencySeverity.SERIOUS) {
                    emergency.setStatus(EmergencyStatus.TRANSPORTING);
                    log("Trasladando paciente de emergencia ID: " + emergency.getId() + " al hospital");
                    Thread.sleep(2000 + new Random().nextInt(3000));
                }

                synchronized (emergency) {
                    emergency.setStatus(EmergencyStatus.COMPLETED);
                    emergencyRepository.delete(emergency.getId());
                    emergencyRepository.save(emergency);

                    completedEmergencies.incrementAndGet();

                    ambulance.setStatus(ResourceStatus.AVAILABLE);
                    medicalTeam.setStatus(ResourceStatus.AVAILABLE);
                    resourceRepository.save(ambulance);
                    resourceRepository.save(medicalTeam);
                }

                log("Emergencia ID: " + emergency.getId() + " completada. Recursos liberados.");

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        attentionThread.setDaemon(true);
        attentionThread.start();
    }

    public AtomicInteger getEmergencyIdCounter() {
        return emergencyIdCounter;
    }
}
