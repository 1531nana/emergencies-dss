package org.iudigital.emergencies.infrastructure.adapters.in.console;

import org.iudigital.emergencies.application.service.EmergencyService;
import org.iudigital.emergencies.domain.model.*;
import org.iudigital.emergencies.domain.ports.out.ResourceRepositoryPort;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class ConsoleAdapter {

    private final EmergencyService emergencyService;
    private final ResourceRepositoryPort resourceRepository; // Needed for status display

    public ConsoleAdapter(EmergencyService emergencyService, ResourceRepositoryPort resourceRepository) {
        this.emergencyService = emergencyService;
        this.resourceRepository = resourceRepository;
    }

    public void start() {
        Thread uiThread = new Thread(() -> {
            Scanner scanner = new Scanner(System.in);

            System.out.println("\n=== SISTEMA DE GESTIÓN DE EMERGENCIAS ===");
            System.out.println("Comandos disponibles:");
            System.out.println("1 - Reportar nueva emergencia manualmente");
            System.out.println("2 - Activar/Desactivar simulación automática");
            System.out.println("3 - Ver estado del sistema");
            System.out.println("exit - Salir del sistema");
            System.out.println("========================================\n");

            while (!Thread.currentThread().isInterrupted()) {
                try {
                    System.out.print("Ingrese comando: ");
                    String input = scanner.nextLine().trim();

                    switch (input) {
                        case "1":
                            reportManualEmergency(scanner);
                            break;
                        case "2":
                            emergencyService.toggleAutoSimulation();
                            break;
                        case "3":
                            displaySystemStatus();
                            break;
                        case "exit":
                            emergencyService.stopSystem();
                            return;
                        default:
                            System.out.println("Comando no reconocido. Use 1, 2, 3 o 'exit'");
                    }
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        });

        uiThread.setDaemon(false);
        uiThread.start();
    }

    private void reportManualEmergency(Scanner scanner) {
        try {
            System.out.println("\n=== REPORTAR NUEVA EMERGENCIA ===");

            System.out.print("Ubicación: ");
            String location = scanner.nextLine().trim();

            System.out.print("Descripción del incidente: ");
            String description = scanner.nextLine().trim();

            System.out.println("Severidad:");
            System.out.println("1 - CRÍTICA (riesgo inmediato de vida)");
            System.out.println("2 - GRAVE (potencialmente mortal)");
            System.out.println("3 - MODERADA (requiere atención médica)");
            System.out.println("4 - MENOR (no urgente)");
            System.out.print("Seleccione severidad (1-4): ");

            int severityChoice = Integer.parseInt(scanner.nextLine().trim());
            EmergencySeverity severity;

            switch (severityChoice) {
                case 1:
                    severity = EmergencySeverity.CRITICAL;
                    break;
                case 2:
                    severity = EmergencySeverity.SERIOUS;
                    break;
                case 3:
                    severity = EmergencySeverity.MODERATE;
                    break;
                case 4:
                    severity = EmergencySeverity.MINOR;
                    break;
                default:
                    System.out.println("Opción inválida. Asignando severidad MODERADA por defecto.");
                    severity = EmergencySeverity.MODERATE;
            }

            Emergency emergency = new Emergency(
                    emergencyService.getEmergencyIdCounter().getAndIncrement(),
                    severity,
                    location,
                    description);

            emergencyService.reportEmergency(emergency);

            System.out.println("✓ Emergencia reportada exitosamente:");
            System.out.println("  ID: " + emergency.getId());
            System.out.println("  Severidad: " + emergency.getSeverity());
            System.out.println("  Ubicación: " + emergency.getLocation());
            System.out.println("  Descripción: " + emergency.getDescription());
            System.out.println("================================\n");

        } catch (NumberFormatException e) {
            System.out.println("Error: Debe ingresar un número válido para la severidad.");
        } catch (Exception e) {
            System.out.println("Error al reportar emergencia: " + e.getMessage());
        }
    }

    private void displaySystemStatus() {
        System.out.println("\n=================== ESTADO DEL SISTEMA DE EMERGENCIAS ===================");
        System.out.println("Hora actual: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        System.out.println(
                "Simulación automática: " + (emergencyService.isAutoSimulationEnabled() ? "ACTIVADA" : "DESACTIVADA"));
        System.out.println("Total emergencias recibidas: " + emergencyService.getTotalEmergencies());
        System.out.println("Emergencias completadas: " + emergencyService.getCompletedEmergencies());
        System.out.println("Emergencias en cola de priorización: " + emergencyService.getPrioritizedQueueSize());
        System.out.println("Emergencias activas: " + emergencyService.getActiveEmergencies().size()); // This might be
                                                                                                      // different if we
                                                                                                      // filter

        System.out.println("\nESTADO DE RECURSOS:");
        Map<ResourceStatus, Integer> ambulanceStatusCount = new HashMap<>();
        Map<ResourceStatus, Integer> teamStatusCount = new HashMap<>();

        for (Resource resource : resourceRepository.findAll()) {
            if (resource.getType() == ResourceType.AMBULANCE) {
                ambulanceStatusCount.put(resource.getStatus(),
                        ambulanceStatusCount.getOrDefault(resource.getStatus(), 0) + 1);
            } else {
                teamStatusCount.put(resource.getStatus(),
                        teamStatusCount.getOrDefault(resource.getStatus(), 0) + 1);
            }
        }

        System.out.println("Ambulancias - Disponibles: " +
                ambulanceStatusCount.getOrDefault(ResourceStatus.AVAILABLE, 0) +
                ", En camino: " +
                ambulanceStatusCount.getOrDefault(ResourceStatus.EN_ROUTE, 0) +
                ", Ocupadas: " +
                ambulanceStatusCount.getOrDefault(ResourceStatus.BUSY, 0));

        System.out.println("Equipos Médicos - Disponibles: " +
                teamStatusCount.getOrDefault(ResourceStatus.AVAILABLE, 0) +
                ", En camino: " +
                teamStatusCount.getOrDefault(ResourceStatus.EN_ROUTE, 0) +
                ", Ocupados: " +
                teamStatusCount.getOrDefault(ResourceStatus.BUSY, 0));

        if (!emergencyService.getActiveEmergencies().isEmpty()) {
            System.out.println("\nEMERGENCIAS ACTIVAS:");
            emergencyService.getActiveEmergencies().forEach(emergency -> {
                if (emergency.getStatus() != EmergencyStatus.COMPLETED) {
                    System.out.println("ID: " + emergency.getId() +
                            " | Gravedad: " + emergency.getSeverity() +
                            " | Estado: " + emergency.getStatus() +
                            " | Ubicación: " + emergency.getLocation() +
                            " | Tiempo: " + emergency.getElapsedTimeInMinutes() + " min");
                }
            });
        }
        System.out.println("=====================================================================\n");
    }
}
