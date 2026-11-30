package AnimalSystem;

import AnimalSystem.enums.AnimalCondition;
import AnimalSystem.enums.AnimalType;
import AnimalSystem.enums.TeamStatus;
import AnimalSystem.exception.InvalidIncidentException;
import AnimalSystem.manager.FileManager;
import AnimalSystem.manager.IncidentManager;
import AnimalSystem.model.*;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static int incidentCounter = 100;

    public static void main(String[] args) {
        IncidentManager manager = new IncidentManager();
        Scanner scanner = new Scanner(System.in);

        // Preload bootstrap teams (exact skill alignment)
        RescueTeam team1 = new RescueTeam("T1", "Bird & High Reach Rescue Squad", 2, TeamStatus.AVAILABLE);
        team1.addSupportedAnimalType(AnimalType.BIRD);
        team1.addSkill("Bird Handling");
        team1.addSkill("Tree/Rope Climbing");
        team1.addEquipment(new Equipment("EQ-1", "Tree Climbing Harness", "Climbing"));

        RescueTeam team2 = new RescueTeam("T2", "Reptile & Water Rescue Unit", 2, TeamStatus.AVAILABLE);
        team2.addSupportedAnimalType(AnimalType.REPTILE);
        team2.addSupportedAnimalType(AnimalType.AMPHIBIAN);
        team2.addSkill("Reptile Handling");
        team2.addSkill("Water Rescue");
        team2.addEquipment(new Equipment("EQ-2", "Reptile Snake Tong", "Containment"));

        RescueTeam team3 = new RescueTeam("T3", "General Mammal Response Team", 3, TeamStatus.AVAILABLE);
        team3.addSupportedAnimalType(AnimalType.MAMMAL);
        team3.addSkill("Large Animal Handling");
        team3.addSkill("Emergency First Aid");
        team3.addEquipment(new Equipment("EQ-3", "Heavy Duty Animal Carrier", "Transport"));

        manager.registerTeam(team1);
        manager.registerTeam(team2);
        manager.registerTeam(team3);

        System.out.println("**************************************************");
        System.out.println("   URBAN WILDLIFE RESCUE COORDINATION SYSTEM      ");
        System.out.println("**************************************************");

        boolean running = true;
        while (running) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Load Incidents from CSV File (Concurrent Ingestion)");
            System.out.println("2. Report New Incident Manually");
            System.out.println("3. View All Incidents & Priority Ratings");
            System.out.println("4. Assign Teams to Pending Incidents");
            System.out.println("5. Export Incident Report to File");
            System.out.println("6. Exit");
            System.out.print("Select an option (1-6): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> handleLoadFromCSV(scanner, manager);
                case "2" -> handleReportIncident(scanner, manager);
                case "3" -> displayAllIncidents(manager);
                case "4" -> handleAutoMatch(manager);
                case "5" -> handleExportReport(manager);
                case "6" -> {
                    running = false;
                    System.out.println("Exiting system. Rescue coordination concluded.");
                }
                default -> System.out.println("Invalid option. Please choose a number from 1 to 6.");
            }
        }

        scanner.close();
    }

    private static void handleLoadFromCSV(Scanner scanner, IncidentManager manager) {
        System.out.print("\nEnter CSV file path (press Enter for default 'incidents.csv'): ");
        String filePath = scanner.nextLine().trim();
        if (filePath.isEmpty()) {
            filePath = "incidents.csv";
        }
        FileManager.loadIncidentsFromCSV(filePath, manager);
    }

    private static void handleReportIncident(Scanner scanner, IncidentManager manager) {
        System.out.println("\n--- Incident Intake Form ---");

        System.out.print("Enter animal species (e.g. Python, Barn Owl, Stray Dog): ");
        String species = scanner.nextLine().trim();

        System.out.println("Select Animal Type:");
        System.out.println("  1. BIRD\n  2. REPTILE\n  3. MAMMAL\n  4. AMPHIBIAN");
        System.out.print("Choice: ");
        String typeChoice = scanner.nextLine().trim();
        AnimalType type = switch (typeChoice) {
            case "1" -> AnimalType.BIRD;
            case "2" -> AnimalType.REPTILE;
            case "4" -> AnimalType.AMPHIBIAN;
            default -> AnimalType.MAMMAL;
        };

        System.out.println("Select Animal Condition:");
        System.out.println("  1. INJURED\n  2. TRAPPED\n  3. ABANDONED\n  4. DISPLACED");
        System.out.print("Choice: ");
        String condChoice = scanner.nextLine().trim();
        AnimalCondition condition = switch (condChoice) {
            case "1" -> AnimalCondition.INJURED;
            case "2" -> AnimalCondition.TRAPPED;
            case "3" -> AnimalCondition.ABANDONED;
            default -> AnimalCondition.DISPLACED;
        };

        System.out.print("Approximate Location (e.g. River Canal, Highway Road, Tree Roof): ");
        String location = scanner.nextLine().trim();

        System.out.print("Number of animals involved: ");
        int animalCount = 1;
        try {
            animalCount = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException ignored) {}

        System.out.print("Is there immediate danger / emergency? (y/n): ");
        boolean isEmergency = scanner.nextLine().trim().equalsIgnoreCase("y");

        System.out.print("Reporter Name: ");
        String repName = scanner.nextLine().trim();
        System.out.print("Reporter Phone: ");
        String repPhone = scanner.nextLine().trim();

        String incidentId = "INC-" + (++incidentCounter);
        Reporter reporter = new Reporter("REP-" + incidentCounter, repName, repPhone, "reporter@rescue.lk", false);

        RescueIncident incident = new RescueIncident(incidentId, animalCount, location, isEmergency, reporter);
        incident.setCondition(condition);
        incident.addInvolvedAnimal(new Animal("A-" + incidentId, species, type));

        try {
            manager.registerIncident(incident);
            // Append to CSV persistence store
            FileManager.saveIncidentToCSV("incidents.csv", incident);

            System.out.printf("%n[Success] Incident %s recorded! Status: PENDING | Priority Score: %d | Priority Level: %s%n",
                    incidentId, incident.getPriorityScore(), incident.getPriorityLevel());
        } catch (InvalidIncidentException e) {
            System.err.println("\n[Validation Error] Failed to register incident: " + e.getMessage());
        }
    }

    private static void displayAllIncidents(IncidentManager manager) {
        List<RescueIncident> incidents = manager.getAllIncidents();
        System.out.println("\n----------------------------- ACTIVE INCIDENT REGISTRY -----------------------------");
        if (incidents.isEmpty()) {
            System.out.println("No incidents currently registered.");
            return;
        }

        for (RescueIncident inc : incidents) {
            String teamInfo = inc.getAssignedTeam() != null ? inc.getAssignedTeam().getTeamName() : "PENDING ASSIGNMENT";
            System.out.printf("[%s] Loc: %-22s | Animals: %-2d | Score: %-3d | Priority: %-8s | Status: %-8s | Team: %s%n",
                    inc.getIncidentId(),
                    inc.getLocation(),
                    inc.getAnimalCount(),
                    inc.getPriorityScore(),
                    inc.getPriorityLevel(),
                    inc.getStatus(),
                    teamInfo);
        }
    }

    private static void handleAutoMatch(IncidentManager manager) {
        System.out.println("\nRunning skill, animal category, and equipment matching on pending incidents...");
        manager.autoMatchPendingIncidents();
        System.out.println("Teams assigned. View details in Option 3.");
    }

    private static void handleExportReport(IncidentManager manager) {
        String filename = "rescue_report.txt";
        FileManager.generateRescueReport(filename, manager.getAllIncidents());
        System.out.printf("Report exported to '%s' with %d records.%n",
                filename, manager.getAllIncidents().size());
    }
}