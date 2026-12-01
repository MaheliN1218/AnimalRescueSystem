package AnimalSystem;

import AnimalSystem.enums.AnimalCondition;
import AnimalSystem.enums.AnimalType;
import AnimalSystem.enums.IncidentStatus;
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

        // Pre-populate default rescue teams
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

        // Auto-load saved records from CSV at startup
        int loadedCount = FileManager.loadIncidentsFromCSV("incidents.csv", manager);
        System.out.printf("[Startup] %d existing incident record(s) restored into active memory.%n", loadedCount);

        boolean running = true;
        while (running) {
            System.out.println("\n--- IDENTIFY USER ROLE ---");
            System.out.println("1. Public Reporter");
            System.out.println("2. Rescue Staff / Admin");
            System.out.println("3. Exit System");
            System.out.print("Select your role (1-3): ");

            String roleChoice = scanner.nextLine().trim();

            switch (roleChoice) {
                case "1" -> runReporterMenu(scanner, manager);
                case "2" -> runStaffMenu(scanner, manager);
                case "3" -> {
                    running = false;
                    System.out.println("Exiting system. Rescue coordination concluded.");
                }
                default -> System.out.println("Invalid selection. Please enter 1, 2, or 3.");
            }
        }

        scanner.close();
    }

    // =========================================================================
    // ROLE-SPECIFIC MENUS
    // =========================================================================

    private static void runReporterMenu(Scanner scanner, IncidentManager manager) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- PUBLIC REPORTER MENU ---");
            System.out.println("1. Report New Incident");
            System.out.println("2. Return to Role Selection");
            System.out.print("Select an option (1-2): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> handleReportIncident(scanner, manager);
                case "2" -> back = true;
                default -> System.out.println("Invalid option. Please enter 1 or 2.");
            }
        }
    }

    private static void runStaffMenu(Scanner scanner, IncidentManager manager) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- RESCUE STAFF & ADMIN MENU ---");
            System.out.println("1. View All Incidents & Priority Ratings");
            System.out.println("2. Assign Teams to Pending Incidents");
            System.out.println("3. Update Incident Status");
            System.out.println("4. Add Equipment to Team");
            System.out.println("5. Add Member to Team");
            System.out.println("6. Export Incident Report to File");
            System.out.println("7. Return to Role Selection");
            System.out.print("Select an option (1-7): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> displayAllIncidents(manager);
                case "2" -> handleAutoMatch(manager);
                case "3" -> handleUpdateIncidentStatus(scanner, manager);
                case "4" -> handleAddEquipment(scanner, manager);
                case "5" -> handleAddTeamMember(scanner, manager);
                case "6" -> handleExportReport(manager);
                case "7" -> back = true;
                default -> System.out.println("Invalid option. Please enter a number from 1 to 7.");
            }
        }
    }

    // =========================================================================
    // INTAKE & ACTION HANDLERS
    // =========================================================================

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

        // 2. Validate Animal Type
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

        // 3. Validate Animal Condition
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

        // 8. Validate Reporter Phone Number (10 Digits)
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

            manager.registerIncident(incident);
            FileManager.saveIncidentToCSV("incidents.csv", incident);

            System.out.printf("%n[Success] Incident %s recorded and persisted! %nStatus: %s | Priority Score: %d | Priority Level: %s%n",
                    incidentId, incident.getStatus(), incident.getPriorityScore(), incident.getPriorityLevel());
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
            System.out.printf("[%s] Loc: %-22s | Animals: %-2d | Score: %-3d | Priority: %-8s | Status: %-11s | Team: %s%n",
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
        System.out.println("Teams assigned. View details in Option 1.");
    }

    private static void handleUpdateIncidentStatus(Scanner scanner, IncidentManager manager) {
        System.out.println("\n--- UPDATE INCIDENT STATUS ---");
        List<RescueIncident> incidents = manager.getAllIncidents();

        if (incidents.isEmpty()) {
            System.out.println("No incidents registered to update.");
            return;
        }

        RescueIncident incident = null;
        String incidentId = "";
        while (incident == null) {
            System.out.print("Enter Incident ID to update (e.g. INC-101): ");
            incidentId = scanner.nextLine().trim();
            if (incidentId.isEmpty()) {
                System.out.println("Incident ID cannot be empty. Please try again.");
                continue;
            }
            incident = manager.getIncident(incidentId);
            if (incident == null) {
                System.out.printf("Incident ID '%s' not found. Please try again.%n", incidentId);
            }
        }

        System.out.printf("Current Status of %s: %s%n", incidentId, incident.getStatus());

        IncidentStatus newStatus = null;
        while (newStatus == null) {
            System.out.println("Select New Status:");
            System.out.println("  1. REPORTED");
            System.out.println("  2. PENDING");
            System.out.println("  3. ASSIGNED");
            System.out.println("  4. IN_PROGRESS");
            System.out.println("  5. RESOLVED");
            System.out.println("  6. CANCELLED");
            System.out.print("Choice (1-6): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> newStatus = IncidentStatus.REPORTED;
                case "2" -> newStatus = IncidentStatus.PENDING;
                case "3" -> newStatus = IncidentStatus.ASSIGNED;
                case "4" -> newStatus = IncidentStatus.IN_PROGRESS;
                case "5" -> newStatus = IncidentStatus.RESOLVED;
                case "6" -> newStatus = IncidentStatus.CANCELLED;
                default -> System.out.println("Invalid choice! Please select a number from 1 to 6.\n");
            }
        }

        boolean success = manager.updateIncidentStatus(incidentId, newStatus);
        if (success) {
            System.out.printf("%n[Success] Incident %s status updated to %s.%n", incidentId, newStatus);
        } else {
            System.out.println("Failed to update incident status.");
        }
    }

    private static void handleAddEquipment(Scanner scanner, IncidentManager manager) {
        System.out.println("\n--- ADD EQUIPMENT TO TEAM ---");
        RescueTeam team = selectTeam(scanner, manager);
        if (team == null) return;

        String eqName = "";
        while (eqName.isEmpty()) {
            System.out.print("Enter Equipment Name (e.g., Thermal Camera, Snake Tong): ");
            eqName = scanner.nextLine().trim();
            if (eqName.isEmpty()) {
                System.out.println("Equipment name cannot be empty. Please try again.");
            }
        }

        String eqType = "";
        while (eqType.isEmpty()) {
            System.out.print("Enter Equipment Category (e.g., Containment, Climbing, Medical): ");
            eqType = scanner.nextLine().trim();
            if (eqType.isEmpty()) {
                System.out.println("Equipment category cannot be empty. Please try again.");
            }
        }

        String eqId = "EQ-" + (System.currentTimeMillis() % 10000);
        Equipment equipment = new Equipment(eqId, eqName, eqType);
        team.addEquipment(equipment);

        System.out.printf("%n[Success] Added '%s' (%s) to %s!%n", eqName, eqType, team.getTeamName());
    }

    private static void handleAddTeamMember(Scanner scanner, IncidentManager manager) {
        System.out.println("\n--- ADD TEAM MEMBER ---");
        RescueTeam team = selectTeam(scanner, manager);
        if (team == null) return;

        String memberName = "";
        while (memberName.isEmpty()) {
            System.out.print("Enter Member Name: ");
            memberName = scanner.nextLine().trim();
            if (memberName.isEmpty()) {
                System.out.println("Member name cannot be empty. Please try again.");
            }
        }

        String expertise = "";
        while (expertise.isEmpty()) {
            System.out.print("Enter Expertise (e.g., Tree Climbing, Reptile Handling, Vet Tech): ");
            expertise = scanner.nextLine().trim();
            if (expertise.isEmpty()) {
                System.out.println("Expertise cannot be empty. Please try again.");
            }
        }

        TeamMember member = null;
        while (member == null) {
            System.out.print("Enter Member Phone (10 digits): ");
            String phone = scanner.nextLine().trim();
            String staffId = "M-" + (System.currentTimeMillis() % 10000);
            String email = memberName.toLowerCase().replaceAll("\\s+", ".") + "@rescue.lk";

            try {
                member = new TeamMember(staffId, memberName, phone, email, expertise);
            } catch (InvalidIncidentException e) {
                System.out.println("Invalid phone number format! Must contain exactly 10 digits. Please try again.");
            }
        }

        team.addMember(member);
        System.out.printf("%n[Success] Added %s (%s) to %s!%n", memberName, expertise, team.getTeamName());
    }

    private static RescueTeam selectTeam(Scanner scanner, IncidentManager manager) {
        List<RescueTeam> teams = manager.getAllTeams();
        if (teams == null || teams.isEmpty()) {
            System.out.println("No registered rescue teams found in the system.");
            return null;
        }

        System.out.println("Available Teams:");
        for (int i = 0; i < teams.size(); i++) {
            System.out.printf("  %d. [%s] %s%n", i + 1, teams.get(i).getTeamId(), teams.get(i).getTeamName());
        }

        int choice = -1;
        while (choice < 1 || choice > teams.size()) {
            System.out.printf("Select a team (1-%d): ", teams.size());
            String input = scanner.nextLine().trim();
            try {
                choice = Integer.parseInt(input);
                if (choice < 1 || choice > teams.size()) {
                    System.out.println("Selection out of range. Please choose a valid team number.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid number.");
            }
        }

        return teams.get(choice - 1);
    }

    private static void handleExportReport(IncidentManager manager) {
        String filename = "rescue_report.txt";
        FileManager.generateRescueReport(filename, manager.getAllIncidents());
        System.out.printf("Report exported to '%s' with %d records.%n",
                filename, manager.getAllIncidents().size());
    }
}