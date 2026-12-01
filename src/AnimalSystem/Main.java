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

        // Automatically load previously saved incidents from CSV file on application startup
        int loadedCount = FileManager.loadIncidentsFromCSV("incidents.csv", manager);
        System.out.printf("[Startup] %d existing incident records restored into active memory.%n", loadedCount);

        boolean running = true;
        while (running) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Report New Incident");
            System.out.println("2. View All Incidents & Priority Ratings");
            System.out.println("3. Assign Teams to Pending Incidents");
            System.out.println("4. Export Incident Report to File");
            System.out.println("5. Exit");
            System.out.print("Select an option (1-5): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> handleReportIncident(scanner, manager);
                case "2" -> displayAllIncidents(manager);
                case "3" -> handleAutoMatch(manager);
                case "4" -> handleExportReport(manager);
                case "5" -> {
                    running = false;
                    System.out.println("Exiting system. Rescue coordination concluded.");
                }
                default -> System.out.println("Invalid option. Please choose a number from 1 to 5.");
            }
        }

        scanner.close();
    }

    private static void handleReportIncident(Scanner scanner, IncidentManager manager) {
        System.out.println("\n--- Incident Intake Form ---");

        // 1. Validate Animal Species
        String species = "";
        while (species.isEmpty()) {
            System.out.print("Enter animal species (e.g. Python, Barn Owl, Stray Dog): ");
            species = scanner.nextLine().trim();
            if (species.isEmpty()) {
                System.out.println("Species name cannot be empty. Please enter a valid species.");
            }
        }

        // 2. Validate Animal Type Selection
        AnimalType type = null;
        while (type == null) {
            System.out.println("Select Animal Type:");
            System.out.println("  1. BIRD\n  2. REPTILE\n  3. MAMMAL\n  4. AMPHIBIAN");
            System.out.print("Choice: ");
            String typeChoice = scanner.nextLine().trim();
            switch (typeChoice) {
                case "1" -> type = AnimalType.BIRD;
                case "2" -> type = AnimalType.REPTILE;
                case "3" -> type = AnimalType.MAMMAL;
                case "4" -> type = AnimalType.AMPHIBIAN;
                default -> System.out.println("Invalid selection. Please choose 1, 2, 3, or 4.\n");
            }
        }

        // 3. Validate Animal Condition Selection
        AnimalCondition condition = null;
        while (condition == null) {
            System.out.println("Select Animal Condition:");
            System.out.println("  1. INJURED\n  2. TRAPPED\n  3. ABANDONED\n  4. DISPLACED");
            System.out.print("Choice: ");
            String condChoice = scanner.nextLine().trim();
            switch (condChoice) {
                case "1" -> condition = AnimalCondition.INJURED;
                case "2" -> condition = AnimalCondition.TRAPPED;
                case "3" -> condition = AnimalCondition.ABANDONED;
                case "4" -> condition = AnimalCondition.DISPLACED;
                default -> System.out.println("Invalid selection. Please choose 1, 2, 3, or 4.\n");
            }
        }

        // 4. Validate Location
        String location = "";
        while (location.isEmpty()) {
            System.out.print("Approximate Location (e.g. River Canal, Highway Road, Tree Roof): ");
            location = scanner.nextLine().trim();
            if (location.isEmpty()) {
                System.out.println("Location cannot be empty. Please enter a valid location.");
            }
        }

        // 5. Validate Number of Animals
        int animalCount = 0;
        while (animalCount < 1) {
            System.out.print("Number of animals involved (at least 1): ");
            String input = scanner.nextLine().trim();
            try {
                animalCount = Integer.parseInt(input);
                if (animalCount < 1) {
                    System.out.println("Animal count must be at least 1.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number format! Please enter a valid whole number.");
            }
        }

        // 6. Emergency Status
        System.out.print("Is there immediate danger / emergency? (y/n): ");
        boolean isEmergency = scanner.nextLine().trim().equalsIgnoreCase("y");

        // 7. Validate Reporter Name
        String repName = "";
        while (repName.isEmpty()) {
            System.out.print("Reporter Name: ");
            repName = scanner.nextLine().trim();
            if (repName.isEmpty()) {
                System.out.println("Reporter name cannot be empty. Please enter a valid name.");
            }
        }

        // 8. Validate Reporter Phone Number (Must be 10 digits)
        Reporter reporter = null;
        while (reporter == null) {
            System.out.print("Reporter Phone (10 digits): ");
            String repPhone = scanner.nextLine().trim();
            try {
                reporter = new Reporter("REP-" + (incidentCounter + 1), repName, repPhone, "reporter@rescue.lk", false);
            } catch (InvalidIncidentException e) {
                System.out.println("Invalid phone number format! Must contain exactly 10 digits. Please try again.");
            }
        }

        String incidentId = "INC-" + (++incidentCounter);

        try {
            RescueIncident incident = new RescueIncident(incidentId, animalCount, location, isEmergency, reporter);
            incident.setCondition(condition);
            incident.addInvolvedAnimal(new Animal("A-" + incidentId, species, type));

            // Register in memory
            manager.registerIncident(incident);
            // Append immediately to CSV file store
            FileManager.saveIncidentToCSV("incidents.csv", incident);

            System.out.printf("%n[Success] Incident %s recorded and saved! %nStatus: PENDING | Priority Score: %d | Priority Level: %s%n",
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
        System.out.println("Teams assigned. View details in Option 2.");
    }

    private static void handleExportReport(IncidentManager manager) {
        String filename = "rescue_report.txt";
        FileManager.generateRescueReport(filename, manager.getAllIncidents());
        System.out.printf("Report exported to '%s' with %d records.%n",
                filename, manager.getAllIncidents().size());
    }
}