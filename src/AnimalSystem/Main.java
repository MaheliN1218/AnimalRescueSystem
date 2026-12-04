package AnimalSystem;

import AnimalSystem.enums.*;
import AnimalSystem.exception.InvalidIncidentException;
import AnimalSystem.exception.TeamAssignException;
import AnimalSystem.manager.FileManager;
import AnimalSystem.manager.IncidentManager;
import AnimalSystem.model.*;

import java.util.*;

public class Main {
    public static void main(String[] args) {
        IncidentManager manager = new IncidentManager();
        RescueCoordinator coordinator = new RescueCoordinator("COORD-01", "Chief Coordinator", "0771112233", "coord@rescue.lk");
        coordinator.setIncidentManager(manager);

        Scanner scanner = new Scanner(System.in);
        FileManager.loadTeamsFromCSV("teams.csv", manager);
        FileManager.loadIncidentsFromCSV("incidents.csv", manager);

        boolean running = true;
        while (running) {
            System.out.println("\n=========================================");
            System.out.println("  URBAN WILDLIFE RESCUE MAIN MENU        ");
            System.out.println("=========================================");
            System.out.println("1. Incident Reporter");
            System.out.println("2. Team Coordinator");
            System.out.println("3. Rescue Team");
            System.out.println("4. Exit System");
            System.out.print("Select your role (1-4): ");

            String roleChoice = scanner.nextLine().trim();
            switch (roleChoice) {
                case "1" -> runReporterMenu(scanner, manager);
                case "2" -> runCoordinatorMenu(scanner, manager, coordinator);
                case "3" -> runTeamMenu(scanner, manager);
                case "4" -> {
                    FileManager.saveAllTeamsToCSV("teams.csv", manager.getAllTeams());
                    FileManager.saveAllIncidentsToCSV("incidents.csv", manager.getAllIncidents());
                    running = false;
                    System.out.println("Exiting system. All data saved to CSV files.");
                }
                default -> System.out.println("Invalid selection. Please enter 1, 2, 3, or 4.");
            }
        }
        scanner.close();
    }

    private static void runReporterMenu(Scanner scanner, IncidentManager manager) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- REPORTER MENU ---");
            System.out.println("1. Report Incident");
            System.out.println("2. Return to Main Menu");
            System.out.print("Select an option (1-2): ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> handleReportIncident(scanner, manager);
                case "2" -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void handleReportIncident(Scanner scanner, IncidentManager manager) {
        try {
            String incId = manager.nextIncidentId();
            System.out.println("\n--- REPORTER CLASSIFICATION ---");
            System.out.println("Are you a staff member?");
            System.out.println("1. Yes (Staff Member)");
            System.out.println("2. No (Public Citizen)");
            System.out.print("Choice (1-2): ");
            boolean isStaff = scanner.nextLine().trim().equals("1");

            System.out.print("Reporter Name: ");
            String rName = scanner.nextLine().trim();
            System.out.print("Reporter Phone (10 digits): ");
            String rPhone = scanner.nextLine().trim();
            Reporter reporter = new Reporter("REP-" + incId, rName, rPhone, isStaff);

            System.out.print("Enter species (e.g. Eagle, Python, Stray Dog): ");
            String species = scanner.nextLine().trim();

            System.out.println("Select Animal Category:");
            System.out.println("1. BIRD  2. REPTILE  3. MAMMAL  4. AMPHIBIAN  5. OTHER");
            System.out.print("Choice (1-5): ");
            AnimalType type = switch (scanner.nextLine().trim()) {
                case "1" -> AnimalType.BIRD;
                case "2" -> AnimalType.REPTILE;
                case "3" -> AnimalType.MAMMAL;
                case "4" -> AnimalType.AMPHIBIAN;
                default -> AnimalType.OTHER;
            };

            System.out.println("Select Animal Condition:");
            System.out.println("1. INJURED  2. TRAPPED  3. ABANDONED  4. DISPLACED");
            System.out.print("Choice (1-4): ");
            AnimalCondition condition = switch (scanner.nextLine().trim()) {
                case "1" -> AnimalCondition.INJURED;
                case "2" -> AnimalCondition.TRAPPED;
                case "3" -> AnimalCondition.ABANDONED;
                default -> AnimalCondition.DISPLACED;
            };

            System.out.print("Enter location: ");
            String location = scanner.nextLine().trim();
            System.out.print("Enter animal count: ");
            int count = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Is emergency? (y/n): ");
            boolean isEmergency = scanner.nextLine().trim().equalsIgnoreCase("y");

            RescueIncident incident = new RescueIncident(incId, count, location, isEmergency, reporter);
            incident.setCondition(condition);
            incident.addInvolvedAnimal(new Animal("A-" + incId, species, type));

            System.out.print("Required special equipment (e.g. Net, Cage, Stretcher, or leave blank): ");
            String eqInput = scanner.nextLine().trim();
            if (!eqInput.isEmpty()) {
                incident.addToolsNeeded(new Equipment("EQ-REQ-" + incId, eqInput, "Required"));
            }

            manager.registerIncident(incident);
            FileManager.saveAllIncidentsToCSV("incidents.csv", manager.getAllIncidents());
            System.out.printf("%n[Success] Incident %s reported! Type: %s | Status: %s | Priority: %s (%d pts)%n",
                    incId, reporter.isStaff() ? "STAFF" : "PUBLIC",
                    incident.getStatus(), incident.getPriorityLevel(), incident.getPriorityScore());
        } catch (Exception e) {
            System.err.println("[Intake Error] " + e.getMessage());
        }
    }

    private static void runCoordinatorMenu(Scanner scanner, IncidentManager manager, RescueCoordinator coordinator) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- COORDINATOR MENU ---");
            System.out.println("1. View Incidents (Sorted by Priority)");
            System.out.println("2. Register Rescue Team");
            System.out.println("3. Assign Rescue Team");
            System.out.println("4. Update Incident Status");
            System.out.println("5. Generate Rescue Report");
            System.out.println("0. Return to Main Menu");
            System.out.print("Select an option (0-5): ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> displayAllIncidents(manager);
                case "2" -> handleRegisterNewTeam(scanner, manager);
                case "3" -> handleAssignTeam(scanner, manager, coordinator);
                case "4" -> handleUpdateIncidentStatusForCoordinator(scanner, manager, coordinator);
                case "5" -> handleExportReport(manager);
                case "0" -> back = true;
                default -> System.out.println("Invalid choice. Please enter 0-5.");
            }
        }
    }

    private static void runTeamMenu(Scanner scanner, IncidentManager manager) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- RESCUE TEAM MENU ---");
            System.out.println("1. View Team Assigned Incidents & Equipment");
            System.out.println("2. Update Incident Status");
            System.out.println("3. Return to Main Menu");
            System.out.print("Select an option (1-3): ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> handleViewTeamIncidents(scanner, manager);
                case "2" -> handleUpdateIncidentStatus(scanner, manager);
                case "3" -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static RescueTeam promptForTeam(Scanner scanner, IncidentManager manager) {
        while (true) {
            System.out.print("Enter Team ID (e.g. T-01, or 'b' to go back): ");
            String teamId = scanner.nextLine().trim();
            if (teamId.equalsIgnoreCase("b")) return null;
            RescueTeam team = manager.getTeam(teamId);
            if (team != null) return team;
            System.out.println("Team not found for ID '" + teamId + "'. Try again.");
        }
    }

    private static RescueIncident promptForIncident(Scanner scanner, IncidentManager manager) {
        while (true) {
            System.out.print("Enter Incident ID (e.g. INC-1, or 'b' to go back): ");
            String incId = scanner.nextLine().trim();
            if (incId.equalsIgnoreCase("b")) return null;
            RescueIncident inc = manager.getIncident(incId);
            if (inc != null) return inc;
            System.out.println("Incident not found for ID '" + incId + "'. Try again.");
        }
    }

    private static void handleRegisterNewTeam(Scanner scanner, IncidentManager manager) {
        try {
            System.out.print("Team ID (e.g. T-01): ");
            String id = scanner.nextLine().trim();
            System.out.print("Team Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Max Workload Capacity: ");
            int max = Integer.parseInt(scanner.nextLine().trim());

            RescueTeam team = new RescueTeam(id, name, max, TeamStatus.AVAILABLE);

            boolean addingTypes = true;
            while (addingTypes) {
                System.out.println("Select Supported Animal Category:");
                System.out.println("1. BIRD  2. REPTILE  3. MAMMAL  4. AMPHIBIAN  5. OTHER  6. Done");
                System.out.print("Choice (1-6): ");
                switch (scanner.nextLine().trim()) {
                    case "1" -> team.addSupportedAnimalType(AnimalType.BIRD);
                    case "2" -> team.addSupportedAnimalType(AnimalType.REPTILE);
                    case "3" -> team.addSupportedAnimalType(AnimalType.MAMMAL);
                    case "4" -> team.addSupportedAnimalType(AnimalType.AMPHIBIAN);
                    case "5" -> team.addSupportedAnimalType(AnimalType.OTHER);
                    case "6" -> addingTypes = false;
                    default -> System.out.println("Invalid choice.");
                }
            }

            System.out.print("Enter Rescue Skill (e.g. Climbing, First Aid, Tree Rescue, or leave blank): ");
            String skInput = scanner.nextLine().trim();
            if (!skInput.isEmpty()) {
                team.addSkill(skInput);
            }

            System.out.print("Member Name: ");
            String mName = scanner.nextLine().trim();
            System.out.print("Member Phone (10 digits): ");
            String mPhone = scanner.nextLine().trim();
            System.out.print("Member Expertise: ");
            String mExp = scanner.nextLine().trim();
            team.addMember(new TeamMember("M-" + id, mName, mPhone, "member@rescue.lk", mExp));

            boolean addingEq = true;
            while (addingEq) {
                System.out.print("Attach equipment to this team? (y/n): ");
                if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                    System.out.print("Equipment Name: ");
                    String eqName = scanner.nextLine().trim();
                    System.out.print("Equipment Category: ");
                    String eqCat = scanner.nextLine().trim();
                    if (!eqName.isEmpty() && !eqCat.isEmpty()) {
                        String eqId = "EQ-" + id + "-" + (team.getEquipmentList().size() + 1);
                        team.addEquipment(new Equipment(eqId, eqName, eqCat));
                        System.out.printf("[Success] Added '%s' to Team %s.%n", eqName, id);
                    }
                } else {
                    addingEq = false;
                }
            }

            manager.registerTeam(team);
            FileManager.saveAllTeamsToCSV("teams.csv", manager.getAllTeams());
            System.out.printf("[Success] Team [%s] '%s' saved to teams.csv.%n", id, name);
        } catch (Exception e) {
            System.err.println("[Registration Failed] " + e.getMessage());
        }
    }

    private static void handleViewTeamIncidents(Scanner scanner, IncidentManager manager) {
        RescueTeam team = promptForTeam(scanner, manager);
        if (team == null) return;

        System.out.printf("%n=== TEAM [%s] %s ===%n", team.getTeamId(), team.getTeamName());
        System.out.println("Skills: " + (team.getRescueSkills().isEmpty() ? "None" : String.join(", ", team.getRescueSkills())));

        if (team.getEquipmentList().isEmpty()) {
            System.out.println("Equipment: None");
        } else {
            List<String> eqNames = new ArrayList<>();
            for (Equipment eq : team.getEquipmentList()) {
                eqNames.add(eq.getName() + " (" + eq.getCategory() + ")");
            }
            System.out.println("Equipment: " + String.join(", ", eqNames));
        }

        List<String> ongoing = team.getOngoingIncidents();
        System.out.printf("Assigned Incidents (%d / %d):%n", ongoing.size(), team.getMaxWorkload());
        if (ongoing.isEmpty()) {
            System.out.println("No ongoing incidents assigned.");
            return;
        }

        for (String incId : ongoing) {
            RescueIncident inc = manager.getIncident(incId);
            if (inc != null) {
                System.out.printf("[%s] Loc: %s | Priority: %s (%d) | Status: %s | Count: %d%n",
                        inc.getIncidentId(), inc.getLocation(), inc.getPriorityLevel(),
                        inc.getPriorityScore(), inc.getStatus(), inc.getAnimalCount());
            }
        }
    }

    private static void handleAssignTeam(Scanner scanner, IncidentManager manager, RescueCoordinator coordinator) {
        List<RescueIncident> pending = manager.getAllPendingIncidents();
        if (pending.isEmpty()) {
            System.out.println("No pending incidents.");
            return;
        }

        System.out.println("\n--- PENDING INCIDENTS (SORTED BY PRIORITY) ---");
        for (int i = 0; i < pending.size(); i++) {
            RescueIncident inc = pending.get(i);
            String animalTypeStr = inc.getInvolvedAnimals().isEmpty() ? "UNKNOWN" : inc.getInvolvedAnimals().get(0).getType().name();
            System.out.printf("%d. [%s] Loc: %s | Animal Type: %s | Condition: %s | Priority: %s (%d pts)%n",
                    i + 1, inc.getIncidentId(), inc.getLocation(), animalTypeStr,
                    inc.getCondition(), inc.getPriorityLevel(), inc.getPriorityScore());
        }

        try {
            System.out.print("Select incident number to assign: ");
            int idx = Integer.parseInt(scanner.nextLine().trim()) - 1;
            RescueIncident inc = pending.get(idx);

            List<RescueTeam> suitable = manager.findSuitableTeamsConcurrently(inc);
            if (suitable.isEmpty()) {
                System.out.println("No suitable available teams matching animal type, equipment, and workload capacity.");
                return;
            }

            System.out.println("\n--- SUITABLE CANDIDATE TEAMS ---");
            for (int i = 0; i < suitable.size(); i++) {
                RescueTeam t = suitable.get(i);
                System.out.printf(" %d. [%s] %s | Ongoing Workload: %d / %d%n",
                        i + 1, t.getTeamId(), t.getTeamName(), t.getOngoingIncidents().size(), t.getMaxWorkload());
            }

            System.out.print("Select candidate team number to complete assignment: ");
            int tIdx = Integer.parseInt(scanner.nextLine().trim()) - 1;

            boolean success = coordinator.assignTeam(inc.getIncidentId(), suitable.get(tIdx).getTeamId());
            if (success) {
                FileManager.saveAllIncidentsToCSV("incidents.csv", manager.getAllIncidents());
                FileManager.saveAllTeamsToCSV("teams.csv", manager.getAllTeams());
                System.out.printf("[Success] Coordinator assigned Team [%s] to Incident [%s].%n",
                        suitable.get(tIdx).getTeamId(), inc.getIncidentId());
            } else {
                System.err.println("[Assignment Failed]");
            }
        } catch (Exception e) {
            System.err.println("[Invalid Selection]");
        }
    }

    private static void handleUpdateIncidentStatusForCoordinator(Scanner scanner, IncidentManager manager, RescueCoordinator coordinator) {
        RescueIncident inc = promptForIncident(scanner, manager);
        if (inc == null) return;
        String id = inc.getIncidentId();

        System.out.printf("Current Status of %s: %s%n", id, inc.getStatus());
        System.out.println("1. IN_PROGRESS");
        System.out.println("2. RESOLVED");
        System.out.println("3. CANCELLED");
        System.out.print("Choice (1-3): ");

        IncidentStatus status = switch (scanner.nextLine().trim()) {
            case "1" -> IncidentStatus.IN_PROGRESS;
            case "2" -> IncidentStatus.RESOLVED;
            case "3" -> IncidentStatus.CANCELLED;
            default -> null;
        };

        if (status != null && coordinator.updateIncidentStatus(id, status)) {
            FileManager.saveAllIncidentsToCSV("incidents.csv", manager.getAllIncidents());
            FileManager.saveAllTeamsToCSV("teams.csv", manager.getAllTeams());
            System.out.printf("[Success] Incident %s updated to %s.%n", id, status);
        } else {
            System.out.println("Invalid status selection or update blocked.");
        }
    }

    private static void handleUpdateIncidentStatus(Scanner scanner, IncidentManager manager) {
        RescueTeam team = promptForTeam(scanner, manager);
        if (team == null) return;

        List<String> assignedIds = team.getOngoingIncidents();
        if (assignedIds == null || assignedIds.isEmpty()) {
            System.out.printf("Team [%s] %s has no incidents assigned.%n", team.getTeamId(), team.getTeamName());
            return;
        }

        System.out.printf("%nAssigned Incidents for Team [%s]:%n", team.getTeamId());
        for (String incId : assignedIds) {
            RescueIncident assignedInc = manager.getIncident(incId);
            if (assignedInc != null) {
                System.out.printf(" - [%s] Loc: %s | Status: %s | Priority: %s%n",
                        assignedInc.getIncidentId(), assignedInc.getLocation(),
                        assignedInc.getStatus(), assignedInc.getPriorityLevel());
            }
        }

        RescueIncident inc = promptForIncident(scanner, manager);
        if (inc == null) return;
        String id = inc.getIncidentId();

        if (inc.getAssignedTeam() == null || !inc.getAssignedTeam().getTeamId().equals(team.getTeamId())) {
            System.out.printf("[Access Denied] Incident [%s] is not assigned to Team [%s].%n", id, team.getTeamId());
            return;
        }

        System.out.printf("Current Status of %s: %s%n", id, inc.getStatus());
        System.out.println("1. IN_PROGRESS");
        System.out.println("2. RESOLVED");
        System.out.println("3. CANCELLED");
        System.out.print("Choice (1-3): ");

        IncidentStatus status = switch (scanner.nextLine().trim()) {
            case "1" -> IncidentStatus.IN_PROGRESS;
            case "2" -> IncidentStatus.RESOLVED;
            case "3" -> IncidentStatus.CANCELLED;
            default -> null;
        };

        try {
            if (status != null && manager.updateIncidentStatus(id, status)) {
                FileManager.saveAllIncidentsToCSV("incidents.csv", manager.getAllIncidents());
                FileManager.saveAllTeamsToCSV("teams.csv", manager.getAllTeams());
                System.out.printf("[Success] Incident %s updated to %s.%n", id, status);
            } else {
                System.out.println("Invalid status selection.");
            }
        } catch (InvalidIncidentException e) {
            System.err.println("[Status Update Blocked] " + e.getMessage());
        }
    }

    private static void displayAllIncidents(IncidentManager manager) {
        List<RescueIncident> all = manager.getAllIncidents();
        if (all.isEmpty()) {
            System.out.println("No incidents recorded.");
            return;
        }
        for (RescueIncident inc : all) {
            String teamStr = inc.getAssignedTeam() != null ? inc.getAssignedTeam().getTeamName() : "UNASSIGNED";
            String repType = inc.getReporter() != null && inc.getReporter().isStaff() ? "STAFF" : "PUBLIC";
            System.out.printf("[%s] Score: %-3d | Loc: %-15s | Reporter: %-6s | Priority: %-8s | Status: %-11s | Team: %s%n",
                    inc.getIncidentId(), inc.getPriorityScore(), inc.getLocation(), repType, inc.getPriorityLevel(), inc.getStatus(), teamStr);
        }
    }

    private static void handleExportReport(IncidentManager manager) {
        FileManager.generateRescueReport("rescue_report.txt", manager.getAllIncidents());
        System.out.println("Report saved to rescue_report.txt");
    }
}