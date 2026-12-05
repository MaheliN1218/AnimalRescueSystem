package AnimalSystem;

import AnimalSystem.enums.*;
import AnimalSystem.exception.InvalidIncidentException;
import AnimalSystem.exception.TeamAssignException;
import AnimalSystem.manager.FileManager;
import AnimalSystem.manager.IncidentManager;
import AnimalSystem.model.*;
import java.io.IOException;
import java.util.*;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class Main {

    // Held in a static field so the logger configuration is not garbage collected
    private static final Logger APP_LOGGER = Logger.getLogger("AnimalSystem");

    // ===================== LOGGING =====================

    /** Sends all application logs to rescue_system.log instead of the console menu. */
    private static void setupLogging() {
        try {
            FileHandler handler = new FileHandler("rescue_system.log", true);
            handler.setFormatter(new SimpleFormatter());
            APP_LOGGER.addHandler(handler);
            APP_LOGGER.setUseParentHandlers(false);
        } catch (IOException e) {
            System.err.println("[Warning] Could not create log file: " + e.getMessage());
        }
    }

    /** Saves incidents and warns the user if the file could not be written. */
    private static void saveIncidents(IncidentManager manager) {
        if (!FileManager.saveAllIncidentsToCSV("incidents.csv", manager.getAllIncidents())) {
            System.err.println("[File Error] Could not save incidents.csv. See rescue_system.log for details.");
        }
    }

    // ===================== INPUT HELPERS =====================

    /** Keeps asking until the user enters something non-blank. */
    private static String readRequired(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) return input;
            System.out.println("[Error] This field cannot be left blank. Please try again.");
        }
    }

    /** Blank is allowed here (only used for explicitly optional fields). */
    private static String readOptional(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /** Keeps asking until the input is one of the valid options (case-insensitive). */
    private static String readChoice(Scanner scanner, String prompt, String... valid) {
        while (true) {
            String input = readRequired(scanner, prompt);
            for (String v : valid) {
                if (v.equalsIgnoreCase(input)) return input.toLowerCase();
            }
            System.out.println("[Error] Invalid choice. Please enter one of: " + String.join(", ", valid));
        }
    }

    /** Keeps asking until the user enters a whole number between min and max (inclusive). */
    private static int readIntInRange(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            String input = readRequired(scanner, prompt);
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) return value;
                System.out.println("[Error] Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("[Error] Please enter a valid whole number.");
            }
        }
    }

    /** Keeps asking until the user enters a whole number >= min. */
    private static int readRequiredInt(Scanner scanner, String prompt, int min) {
        return readIntInRange(scanner, prompt, min, Integer.MAX_VALUE);
    }

    /** Keeps asking until the user enters exactly 10 digits. */
    private static String readPhone(Scanner scanner, String prompt) {
        while (true) {
            String input = readRequired(scanner, prompt);
            if (input.matches("\\d{10}")) return input;
            System.out.println("[Error] Phone number must contain exactly 10 digits. Please try again.");
        }
    }

    // ===================== MAIN =====================

    public static void main(String[] args) {
        setupLogging();
        IncidentManager manager = new IncidentManager();
        RescueCoordinator coordinator = new RescueCoordinator("COORD-01", "Chief Coordinator", "0771112233");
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
            switch (readChoice(scanner, "Select your role (1-4): ", "1", "2", "3", "4")) {
                case "1" -> runReporterMenu(scanner, manager);
                case "2" -> runCoordinatorMenu(scanner, manager, coordinator);
                case "3" -> runTeamMenu(scanner, manager);
                case "4" -> {
                    FileManager.saveAllTeamsToCSV("teams.csv", manager.getAllTeams());
                    saveIncidents(manager);
                    running = false;
                    System.out.println("Exiting system. All data saved to CSV files.");
                }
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
            switch (readChoice(scanner, "Select an option (1-2): ", "1", "2")) {
                case "1" -> handleReportIncident(scanner, manager);
                case "2" -> back = true;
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
            boolean isStaff = readChoice(scanner, "Choice (1-2): ", "1", "2").equals("1");

            // Re-asks name + phone if the Reporter constructor rejects them
            Reporter reporter;
            while (true) {
                String rName = readRequired(scanner, "Reporter Name: ");
                String rPhone = readPhone(scanner, "Reporter Phone (10 digits): ");
                try {
                    reporter = new Reporter("REP-" + incId, rName, rPhone, isStaff);
                    break;
                } catch (InvalidIncidentException e) {
                    System.out.println("[Error] " + e.getMessage() + " Please try again.");
                }
            }

            String species = readRequired(scanner, "Enter species (e.g. Eagle, Python, Stray Dog): ");
            System.out.println("Select Animal Category:");
            System.out.println("1. BIRD  2. REPTILE  3. MAMMAL  4. AMPHIBIAN  5. OTHER");
            AnimalType type = switch (readChoice(scanner, "Choice (1-5): ", "1", "2", "3", "4", "5")) {
                case "1" -> AnimalType.BIRD;
                case "2" -> AnimalType.REPTILE;
                case "3" -> AnimalType.MAMMAL;
                case "4" -> AnimalType.AMPHIBIAN;
                default -> AnimalType.OTHER;
            };
            System.out.println("Select Animal Condition:");
            System.out.println("1. INJURED  2. TRAPPED  3. ABANDONED  4. DISPLACED");
            AnimalCondition condition = switch (readChoice(scanner, "Choice (1-4): ", "1", "2", "3", "4")) {
                case "1" -> AnimalCondition.INJURED;
                case "2" -> AnimalCondition.TRAPPED;
                case "3" -> AnimalCondition.ABANDONED;
                default -> AnimalCondition.DISPLACED;
            };

            // Re-asks location + count + emergency if the RescueIncident constructor rejects them
            RescueIncident incident;
            while (true) {
                String location = readRequired(scanner, "Enter location: ");
                int count = readRequiredInt(scanner, "Enter animal count: ", 1);
                boolean isEmergency = readChoice(scanner, "Is emergency? (y/n): ", "y", "n").equals("y");
                try {
                    incident = new RescueIncident(incId, count, location, isEmergency, reporter);
                    break;
                } catch (IllegalArgumentException e) {
                    System.out.println("[Error] " + e.getMessage() + " Please try again.");
                }
            }

            incident.setCondition(condition);
            incident.addInvolvedAnimal(new Animal("A-" + incId, species, type));
            // OPTIONAL: blank allowed
            String eqInput = readOptional(scanner, "Required special equipment (comma separated, e.g. Net, Cage, or leave blank): ");
            if (!eqInput.isEmpty()) {
                int eqIdx = 1;
                for (String item : eqInput.split("[,;]")) {
                    if (!item.isBlank()) {
                        incident.addToolsNeeded(new Equipment("EQ-REQ-" + incId + "-" + eqIdx++, item.trim(), "Required"));
                    }
                }
            }
            manager.registerIncident(incident);
            saveIncidents(manager);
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
            switch (readChoice(scanner, "Select an option (0-5): ", "0", "1", "2", "3", "4", "5")) {
                case "1" -> displayAllIncidents(manager);
                case "2" -> handleRegisterNewTeam(scanner, manager);
                case "3" -> handleAssignTeam(scanner, manager, coordinator);
                case "4" -> handleUpdateIncidentStatusForCoordinator(scanner, manager, coordinator);
                case "5" -> handleExportReport(manager);
                case "0" -> back = true;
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
            switch (readChoice(scanner, "Select an option (1-3): ", "1", "2", "3")) {
                case "1" -> handleViewTeamIncidents(scanner, manager);
                case "2" -> handleUpdateIncidentStatus(scanner, manager);
                case "3" -> back = true;
            }
        }
    }

    private static RescueTeam promptForTeam(Scanner scanner, IncidentManager manager) {
        while (true) {
            String teamId = readRequired(scanner, "Enter Team ID (e.g. T-01, or 'b' to go back): ");
            if (teamId.equalsIgnoreCase("b")) return null;
            RescueTeam team = manager.getTeam(teamId);
            if (team != null) return team;
            System.out.println("[Error] Team not found for ID '" + teamId + "'. Try again.");
        }
    }

    private static RescueIncident promptForIncident(Scanner scanner, IncidentManager manager) {
        while (true) {
            String incId = readRequired(scanner, "Enter Incident ID (e.g. INC-1, or 'b' to go back): ");
            if (incId.equalsIgnoreCase("b")) return null;
            RescueIncident inc = manager.getIncident(incId);
            if (inc != null) return inc;
            System.out.println("[Error] Incident not found for ID '" + incId + "'. Try again.");
        }
    }

    private static void handleRegisterNewTeam(Scanner scanner, IncidentManager manager) {
        try {
            // Team ID must be unique
            String id;
            while (true) {
                id = readRequired(scanner, "Team ID (e.g. T-01): ");
                if (manager.getTeam(id) == null) break;
                System.out.println("[Error] A team with ID '" + id + "' already exists. Please enter a different ID.");
            }

            // Re-asks name + capacity if the RescueTeam constructor rejects them
            RescueTeam team;
            String name;
            while (true) {
                name = readRequired(scanner, "Team Name: ");
                int max = readRequiredInt(scanner, "Max Workload Capacity: ", 1);
                try {
                    team = new RescueTeam(id, name, max, TeamStatus.AVAILABLE);
                    break;
                } catch (IllegalArgumentException e) {
                    System.out.println("[Error] " + e.getMessage() + " Please try again.");
                }
            }

            boolean addingTypes = true;
            while (addingTypes) {
                System.out.println("Select Supported Animal Category:");
                System.out.println("1. BIRD  2. REPTILE  3. MAMMAL  4. AMPHIBIAN  5. OTHER  6. Done");
                switch (readChoice(scanner, "Choice (1-6): ", "1", "2", "3", "4", "5", "6")) {
                    case "1" -> team.addSupportedAnimalType(AnimalType.BIRD);
                    case "2" -> team.addSupportedAnimalType(AnimalType.REPTILE);
                    case "3" -> team.addSupportedAnimalType(AnimalType.MAMMAL);
                    case "4" -> team.addSupportedAnimalType(AnimalType.AMPHIBIAN);
                    case "5" -> team.addSupportedAnimalType(AnimalType.OTHER);
                    case "6" -> addingTypes = false;
                }
            }
            // OPTIONAL: blank allowed
            String skInput = readOptional(scanner, "Enter Rescue Skill (comma separated, e.g. extraction, first aid, or leave blank): ");
            if (!skInput.isEmpty()) {
                for (String sk : skInput.split("[,;]")) {
                    if (!sk.isBlank()) team.addSkill(sk.trim());
                }
            }

            // Re-asks member details if the TeamMember constructor rejects them
            while (true) {
                String mName = readRequired(scanner, "Member Name: ");
                String mPhone = readPhone(scanner, "Member Phone (10 digits): ");
                String mExp = readRequired(scanner, "Member Expertise: ");
                try {
                    team.addMember(new TeamMember("M-" + id, mName, mPhone, mExp));
                    break;
                } catch (InvalidIncidentException e) {
                    System.out.println("[Error] " + e.getMessage() + " Please try again.");
                }
            }

            boolean addingEq = true;
            while (addingEq) {
                if (readChoice(scanner, "Attach equipment to this team? (y/n): ", "y", "n").equals("y")) {
                    String eqName = readRequired(scanner, "Equipment Name (comma separated for multiple): ");
                    int eqIdx = team.getEquipmentList().size() + 1;
                    for (String item : eqName.split("[,;]")) {
                        if (!item.isBlank()) {
                            team.addEquipment(new Equipment("EQ-" + id + "-" + eqIdx++, item.trim(), "General"));
                            System.out.printf("[Success] Added '%s' to Team %s.%n", item.trim(), id);
                        }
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
        // Refresh priority scores for all pending incidents in parallel before listing them
        manager.recalculatePrioritiesConcurrently();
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
            int idx = readIntInRange(scanner, "Select incident number to assign: ", 1, pending.size()) - 1;
            RescueIncident inc = pending.get(idx);
            List<RescueTeam> suitable = manager.findSuitableTeamsConcurrently(inc);
            if (suitable.isEmpty()) {
                System.out.println("No suitable available teams matching animal type, skills, equipment, and workload capacity.");
                return;
            }
            System.out.println("\n--- SUITABLE CANDIDATE TEAMS ---");
            for (int i = 0; i < suitable.size(); i++) {
                RescueTeam t = suitable.get(i);
                System.out.printf(" %d. [%s] %s | Ongoing Workload: %d / %d%n",
                        i + 1, t.getTeamId(), t.getTeamName(), t.getOngoingIncidents().size(), t.getMaxWorkload());
            }
            while (true) {
                int tIdx = readIntInRange(scanner, "Select candidate team number to complete assignment: ", 1, suitable.size()) - 1;
                try {
                    boolean success = coordinator.assignTeam(inc.getIncidentId(), suitable.get(tIdx).getTeamId());
                    if (success) {
                        saveIncidents(manager);
                        FileManager.saveAllTeamsToCSV("teams.csv", manager.getAllTeams());
                        System.out.printf("[Success] Coordinator assigned Team [%s] to Incident [%s].%n",
                                suitable.get(tIdx).getTeamId(), inc.getIncidentId());
                    }
                    break;
                } catch (TeamAssignException e) {
                    System.out.println("[Error] " + e.getMessage() + " Please select another team.");
                }
            }
        } catch (Exception e) {
            System.err.println("[Error] " + e.getMessage());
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
        while (true) {
            String choice = readChoice(scanner, "Choice (1-3, or 'b' to go back): ", "1", "2", "3", "b");
            if (choice.equals("b")) return;
            IncidentStatus status = switch (choice) {
                case "1" -> IncidentStatus.IN_PROGRESS;
                case "2" -> IncidentStatus.RESOLVED;
                default -> IncidentStatus.CANCELLED;
            };
            try {
                if (coordinator.updateIncidentStatus(id, status)) {
                    saveIncidents(manager);
                    FileManager.saveAllTeamsToCSV("teams.csv", manager.getAllTeams());
                    System.out.printf("[Success] Incident %s updated to %s.%n", id, status);
                    return;
                }
                System.out.println("[Error] Status could not be updated. Please choose again.");
            } catch (InvalidIncidentException e) {
                System.out.println("[Error] " + e.getMessage() + " Please choose again.");
            }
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

        // Keep asking until the incident belongs to this team (or user types 'b')
        RescueIncident inc;
        while (true) {
            inc = promptForIncident(scanner, manager);
            if (inc == null) return;
            if (inc.getAssignedTeam() != null && inc.getAssignedTeam().getTeamId().equals(team.getTeamId())) break;
            System.out.printf("[Error] Incident [%s] is not assigned to Team [%s]. Please enter one of your assigned incidents.%n",
                    inc.getIncidentId(), team.getTeamId());
        }

        String id = inc.getIncidentId();
        System.out.printf("Current Status of %s: %s%n", id, inc.getStatus());
        System.out.println("1. IN_PROGRESS");
        System.out.println("2. RESOLVED");
        System.out.println("3. CANCELLED");
        while (true) {
            String choice = readChoice(scanner, "Choice (1-3, or 'b' to go back): ", "1", "2", "3", "b");
            if (choice.equals("b")) return;
            IncidentStatus status = switch (choice) {
                case "1" -> IncidentStatus.IN_PROGRESS;
                case "2" -> IncidentStatus.RESOLVED;
                default -> IncidentStatus.CANCELLED;
            };
            try {
                if (manager.updateIncidentStatus(id, status)) {
                    saveIncidents(manager);
                    FileManager.saveAllTeamsToCSV("teams.csv", manager.getAllTeams());
                    System.out.printf("[Success] Incident %s updated to %s.%n", id, status);
                    return;
                }
                System.out.println("[Error] Status could not be updated. Please choose again.");
            } catch (InvalidIncidentException e) {
                System.out.println("[Error] " + e.getMessage() + " Please choose again.");
            }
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