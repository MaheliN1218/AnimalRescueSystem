package AnimalSystem.manager;

import AnimalSystem.enums.AnimalCondition;
import AnimalSystem.enums.AnimalType;
import AnimalSystem.enums.IncidentStatus;
import AnimalSystem.enums.TeamStatus;
import AnimalSystem.model.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FileManager {


    public static boolean saveAllIncidentsToCSV(String filePath, List<RescueIncident> incidents) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("incidentId,animalCount,location,isEmergency,condition,species,animalType,status,teamId,reporterId,reporterName,reporterPhone,isStaff,toolsNeeded");
            for (RescueIncident inc : incidents) {
                String species = inc.getInvolvedAnimals().isEmpty() ? "Unknown" : inc.getInvolvedAnimals().get(0).getSpecies();
                String animalType = inc.getInvolvedAnimals().isEmpty() ? "OTHER" : inc.getInvolvedAnimals().get(0).getType().name();
                String teamId = inc.getAssignedTeam() != null ? inc.getAssignedTeam().getTeamId() : "";
                Reporter r = inc.getReporter();
                List<String> tools = new ArrayList<>();
                for (Equipment item : inc.getToolsNeeded()) {
                    tools.add(item.getName());
                }
                String toolsStr = String.join(";", tools);
                writer.printf("%s,%d,\"%s\",%b,%s,\"%s\",%s,%s,%s,%s,\"%s\",%s,%b,\"%s\"%n",
                        inc.getIncidentId(),
                        inc.getAnimalCount(),
                        escapeCsv(inc.getLocation()),
                        inc.isEmergency(),
                        inc.getCondition().name(),
                        escapeCsv(species),
                        animalType,
                        inc.getStatus().name(),
                        teamId,
                        r != null ? r.getReporterId() : "",
                        r != null ? escapeCsv(r.getName()) : "",
                        r != null ? r.getPhone() : "",
                        r != null && r.isStaff(),
                        escapeCsv(toolsStr));
            }
            return true;
        } catch (IOException e) {
            System.err.println("Failed to save incidents CSV: " + e.getMessage());
            return false;
        }
    }

    public static int loadIncidentsFromCSV(String filePath, IncidentManager manager) {
        int count = 0;
        File file = new File(filePath);
        if (!file.exists()) return 0;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isHeader = true;
            while ((line = br.readLine()) != null) {
                if (isHeader) { isHeader = false; continue; }
                if (line.trim().isEmpty()) continue;
                List<String> data = parseCsvLine(line);
                if (data.size() < 5) continue;
                try {
                    String incidentId = data.get(0).trim();
                    int animalCount = Integer.parseInt(data.get(1).trim());
                    String location = data.get(2).trim();
                    boolean isEmergency = Boolean.parseBoolean(data.get(3).trim());
                    AnimalCondition condition = AnimalCondition.valueOf(data.get(4).trim().toUpperCase());
                    Reporter reporter;
                    if (data.size() >= 13) {
                        String repId = data.get(9).trim().isEmpty() ? "REP-" + incidentId : data.get(9).trim();
                        String repName = data.get(10).trim().isEmpty() ? "Reporter" : data.get(10).trim();
                        String repPhone = data.get(11).trim().isEmpty() ? "0771234567" : data.get(11).trim();
                        boolean isStaff = Boolean.parseBoolean(data.get(12).trim());
                        reporter = new Reporter(repId, repName, repPhone, isStaff);
                    } else {
                        reporter = new Reporter("REP-" + incidentId, "CSV Intake", "0771234567", false);
                    }
                    RescueIncident incident = new RescueIncident(incidentId, animalCount, location, isEmergency, reporter);
                    incident.setCondition(condition);
                    if (data.size() > 5 && !data.get(5).trim().isEmpty()) {
                        String speciesStr = data.get(5).trim();
                        AnimalType type = data.size() > 6 && !data.get(6).trim().isEmpty()
                                ? AnimalType.valueOf(data.get(6).trim().toUpperCase())
                                : AnimalType.OTHER;
                        incident.addInvolvedAnimal(new Animal("A-" + incidentId, speciesStr, type));
                    }
                    if (data.size() > 13 && !data.get(13).trim().isEmpty()) {
                        for (String toolName : data.get(13).split(";")) {
                            if (!toolName.isBlank()) {
                                incident.addToolsNeeded(new Equipment("EQ-REQ-" + incidentId, toolName.trim(), "Required"));
                            }
                        }
                    }
                    manager.registerIncident(incident);

                    IncidentStatus savedStatus = (data.size() > 7 && !data.get(7).trim().isEmpty())
                            ? IncidentStatus.valueOf(data.get(7).trim().toUpperCase())
                            : IncidentStatus.ASSIGNED;

                    if (data.size() > 8 && !data.get(8).trim().isEmpty()) {
                        String teamId = data.get(8).trim();
                        RescueTeam team = manager.getTeam(teamId);
                        if (team != null) {
                            incident.setAssignedTeamDirectly(team);
                            if (!savedStatus.isTerminal()) {
                                team.assignIncident(incidentId);
                            }
                        }
                    }

                    if (data.size() > 7 && !data.get(7).trim().isEmpty()) {
                        incident.updateStatus(savedStatus);
                    }
                    count++;
                } catch (Exception e) {
                    System.err.println("Skipped invalid CSV incident row: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading CSV file: " + e.getMessage());
        }
        return count;
    }

    public static void saveAllTeamsToCSV(String filePath, List<RescueTeam> teams) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("teamId,teamName,maxWorkload,status,supportedTypes,equipment,members,rescueSkills");
            for (RescueTeam team : teams) {
                List<String> typeNames = new ArrayList<>();
                for (AnimalType type : team.getSupportedAnimalTypes()) {
                    typeNames.add(type.name());
                }
                List<String> eqItems = new ArrayList<>();
                for (Equipment eq : team.getEquipmentList()) {
                    eqItems.add(eq.getName() + ":" + eq.getCategory());
                }
                List<String> memItems = new ArrayList<>();
                for (TeamMember m : team.getMembers()) {
                    memItems.add(m.getName() + ":" + m.getPhoneNumber() + ":" + m.getExpertise());
                }
                List<String> skills = new ArrayList<>(team.getRescueSkills());
                writer.printf("%s,\"%s\",%d,%s,\"%s\",\"%s\",\"%s\",\"%s\"%n",
                        escapeCsv(team.getTeamId()),
                        escapeCsv(team.getTeamName()),
                        team.getMaxWorkload(),
                        team.getStatus().name(),
                        escapeCsv(String.join(";", typeNames)),
                        escapeCsv(String.join(";", eqItems)),
                        escapeCsv(String.join(";", memItems)),
                        escapeCsv(String.join(";", skills)));
            }
        } catch (IOException e) {
            System.err.println("Failed to save teams to CSV: " + e.getMessage());
        }
    }

    public static int loadTeamsFromCSV(String filePath, IncidentManager manager) {
        int count = 0;
        File file = new File(filePath);
        if (!file.exists()) return 0;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isHeader = true;
            while ((line = br.readLine()) != null) {
                if (isHeader) { isHeader = false; continue; }
                if (line.trim().isEmpty()) continue;
                List<String> parts = parseCsvLine(line);
                if (parts.size() < 4) continue;
                try {
                    String teamId = parts.get(0).trim();
                    String teamName = parts.get(1).trim();
                    int maxWorkload = Integer.parseInt(parts.get(2).trim());
                    TeamStatus status = TeamStatus.valueOf(parts.get(3).trim().toUpperCase());
                    RescueTeam team = new RescueTeam(teamId, teamName, maxWorkload, status);
                    if (parts.size() > 4 && !parts.get(4).trim().isEmpty()) {
                        for (String t : parts.get(4).split(";")) {
                            try { team.addSupportedAnimalType(AnimalType.valueOf(t.trim().toUpperCase())); } catch (Exception ignored) {}
                        }
                    }
                    if (parts.size() > 5 && !parts.get(5).trim().isEmpty()) {
                        for (String eq : parts.get(5).split(";")) {
                            String[] eqParts = eq.split(":");
                            if (eqParts.length == 2) {
                                team.addEquipment(new Equipment("EQ-" + teamId + "-" + (team.getEquipmentList().size() + 1),
                                        eqParts[0].trim(), eqParts[1].trim()));
                            }
                        }
                    }
                    if (parts.size() > 6 && !parts.get(6).trim().isEmpty()) {
                        for (String mem : parts.get(6).split(";")) {
                            String[] memParts = mem.split(":");
                            if (memParts.length == 3) {
                                team.addMember(new TeamMember("M-" + teamId + "-" + (team.getMembers().size() + 1),
                                        memParts[0].trim(), memParts[1].trim(), memParts[2].trim()));
                            }
                        }
                    }
                    if (parts.size() > 7 && !parts.get(7).trim().isEmpty()) {
                        for (String sk : parts.get(7).split(";")) {
                            team.addSkill(sk.trim());
                        }
                    }
                    manager.registerTeam(team);
                    count++;
                } catch (Exception e) {
                    System.err.println("Skipped invalid team row: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading teams CSV: " + e.getMessage());
        }
        return count;
    }

    public static void generateRescueReport(String filePath, List<RescueIncident> incidents) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("==========================================================================");
            writer.println("               URBAN WILDLIFE RESCUE SYSTEM REPORT                       ");
            writer.println("==========================================================================");
            List<RescueIncident> pending = new ArrayList<>();
            List<RescueIncident> active = new ArrayList<>();
            List<RescueIncident> completed = new ArrayList<>();
            for (RescueIncident inc : incidents) {
                IncidentStatus status = inc.getStatus();
                if (status == IncidentStatus.REPORTED || status == IncidentStatus.PENDING) {
                    pending.add(inc);
                } else if (status == IncidentStatus.ASSIGNED || status == IncidentStatus.IN_PROGRESS) {
                    active.add(inc);
                } else if (status == IncidentStatus.RESOLVED || status == IncidentStatus.CANCELLED) {
                    completed.add(inc);
                }
            }
            Comparator<RescueIncident> priorityOrder = (a, b) -> Integer.compare(b.getPriorityScore(), a.getPriorityScore());
            pending.sort(priorityOrder);
            active.sort(priorityOrder);
            completed.sort(priorityOrder);
            writer.printf("%n[SECTION 1: PENDING / UNASSIGNED INCIDENTS (%d total)]%n", pending.size());
            writer.println("--------------------------------------------------------------------------");
            if (pending.isEmpty()) writer.println("No pending incidents.");
            for (RescueIncident inc : pending) {
                writer.printf("ID: %-10s | Score: %-3d | Priority: %-8s | Loc: %-18s | Emergency: %b%n",
                        inc.getIncidentId(), inc.getPriorityScore(), inc.getPriorityLevel(), inc.getLocation(), inc.isEmergency());
            }
            writer.printf("%n[SECTION 2: IN-PROGRESS / ASSIGNED INCIDENTS (%d total)]%n", active.size());
            writer.println("--------------------------------------------------------------------------");
            if (active.isEmpty()) writer.println("No active incidents.");
            for (RescueIncident inc : active) {
                String teamName = inc.getAssignedTeam() != null ? inc.getAssignedTeam().getTeamName() : "N/A";
                writer.printf("ID: %-10s | Status: %-11s | Team: %-20s | Loc: %s%n",
                        inc.getIncidentId(), inc.getStatus(), teamName, inc.getLocation());
            }
            writer.printf("%n[SECTION 3: COMPLETED / RESOLVED INCIDENTS (%d total)]%n", completed.size());
            writer.println("--------------------------------------------------------------------------");
            if (completed.isEmpty()) writer.println("No completed incidents.");
            for (RescueIncident inc : completed) {
                String teamName = inc.getAssignedTeam() != null ? inc.getAssignedTeam().getTeamName() : "N/A";
                writer.printf("ID: %-10s | Status: %-10s | Resolved By: %-18s | Loc: %s%n",
                        inc.getIncidentId(), inc.getStatus(), teamName, inc.getLocation());
            }
        } catch (IOException e) {
            System.err.println("Failed to generate report: " + e.getMessage());
        }
    }

    private static String escapeCsv(String value) {
        if (value == null) return "";
        return value.replace("\"", "\"\"");
    }

    private static List<String> parseCsvLine(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    sb.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                tokens.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        tokens.add(sb.toString());
        return tokens;
    }
}
