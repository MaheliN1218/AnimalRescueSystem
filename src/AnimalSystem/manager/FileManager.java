package AnimalSystem.manager;

import AnimalSystem.enums.AnimalCondition;
import AnimalSystem.enums.AnimalType;
import AnimalSystem.enums.TeamStatus;
import AnimalSystem.model.*;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

    public static int loadIncidentsFromCSV(String filePath, IncidentManager manager) {
        List<RescueIncident> parsedBatch = new ArrayList<>();
        File file = new File(filePath);

        if (file.exists() == false) {
            System.err.println("[File Error] Incident CSV file not found at: " + filePath);
            return 0;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(",");
                if (parts.length < 9) {
                    System.err.printf("[Warning] Line %d skipped due to missing fields: \"%s\"%n",
                            lineNumber, line.trim());
                    continue;
                }

                try {
                    String incidentId = parts[0].trim();
                    String species = parts[1].trim();
                    AnimalType animalType = AnimalType.valueOf(parts[2].trim().toUpperCase());
                    AnimalCondition condition = AnimalCondition.valueOf(parts[3].trim().toUpperCase());
                    String location = parts[4].trim();
                    int animalCount = Math.max(1, Integer.parseInt(parts[5].trim()));
                    boolean isEmergency = Boolean.parseBoolean(parts[6].trim());
                    String repName = parts[7].trim();
                    String repPhone = parts[8].trim();

                    Reporter reporter = new Reporter("REP-" + incidentId, repName, repPhone, "hotline@rescue.lk", false);
                    RescueIncident incident = new RescueIncident(incidentId, animalCount, location, isEmergency, reporter);
                    incident.setCondition(condition);
                    incident.addInvolvedAnimal(new Animal("A-" + incidentId, species, animalType));

                    parsedBatch.add(incident);

                } catch (IllegalArgumentException e) {
                    System.err.printf("[CSV Warning] Invalid  data at line %d: %s%n", lineNumber, e.getMessage());
                }
            }

            System.out.printf("Done reading file. Running %d tasks...%n%n", parsedBatch.size());

            manager.processIncidentsConcurrently(parsedBatch);

        } catch (IOException e) {
            System.err.println("[File IO Error] Failed to read incident CSV: " + e.getMessage());
        }

        return parsedBatch.size();
    }

    public static int loadTeamsFromCSV(String filePath, IncidentManager manager) {
        int count = 0;
        File file = new File(filePath);

        if (file.exists() == false) {
            System.err.println("[File Error] Teams CSV file not found at: " + filePath);
            return 0;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(",");
                if (parts.length < 4) {
                    System.err.printf("[Warning] Line %d skipped due to missing fields: \"%s\"%n", lineNumber);
                    continue;
                }

                try {
                    String teamId = parts[0].trim();
                    String teamName = parts[1].trim();
                    int maxWorkload = Integer.parseInt(parts[2].trim());
                    TeamStatus status = TeamStatus.valueOf(parts[3].trim().toUpperCase());

                    RescueTeam team = new RescueTeam(teamId, teamName, maxWorkload, status);

                    if (parts.length > 4 && parts[4].trim().isEmpty() == false) {
                        for (String typeStr : parts[4].split(";")) {
                            if (typeStr.trim().isEmpty() == false) {
                                team.addSupportedAnimalType(AnimalType.valueOf(typeStr.trim().toUpperCase()));
                            }
                        }
                    }

                    if (parts.length > 5 && parts[5].trim().isEmpty() == false) {
                        for (String skill : parts[5].split(";")) {
                            if (skill.trim().isEmpty() == false) {
                                team.addSkill(skill.trim());
                            }
                        }
                    }

                    if (parts.length > 6 && parts[6].trim().isEmpty() == false) {
                        for (String eqName : parts[6].split(";")) {
                            if (eqName.trim().isEmpty() == false) {
                                team.addEquipment(new Equipment("EQ-" + teamId, eqName.trim(), "General"));
                            }
                        }
                    }

                    manager.registerTeam(team);
                    count++;

                } catch (IllegalArgumentException e) {
                    System.err.printf("[CSV Warning] Invalid team data format at line %d: %s%n", lineNumber, e.getMessage());
                }
            }

            System.out.println("Successfully added " + count + " teams to the system.");

        } catch (IOException e) {
            System.err.println("[File IO Error] Failed to read teams CSV: " + e.getMessage());
        }

        return count;
    }

    public static void saveIncidentToCSV(String filePath, RescueIncident incident) {
        if (incident == null) {
            return;
        }

        boolean fileExists = new File(filePath).exists();

        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(filePath, true)))) {
            if (fileExists == false) {
                writer.println("IncidentId,Species,AnimalType,Condition,Location,AnimalCount,IsEmergency,ReporterName,ReporterPhone");
            }

            String species = incident.getInvolvedAnimals().isEmpty() ? "Unknown" : incident.getInvolvedAnimals().get(0).getSpecies();
            String animalType = incident.getInvolvedAnimals().isEmpty() ? "MAMMAL" : incident.getInvolvedAnimals().get(0).getType().name();
            String condition = incident.getCondition() != null ? incident.getCondition().name() : "DISPLACED";
            String reporterName = incident.getReporter() != null ? incident.getReporter().getName() : "Anonymous";
            String reporterPhone = incident.getReporter() != null ? incident.getReporter().getPhoneNumber() : "N/A";

            writer.printf("%s,%s,%s,%s,%s,%d,%b,%s,%s%n",
                    incident.getIncidentId(),
                    species,
                    animalType,
                    condition,
                    incident.getLocation(),
                    incident.getAnimalCount(),
                    incident.isEmergency(),
                    reporterName,
                    reporterPhone
            );

        } catch (IOException e) {
            System.err.println("[File IO Error] Failed to append incident to CSV: " + e.getMessage());
        }
    }

    public static void generateRescueReport(String filePath, List<RescueIncident> incidents) {
        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(filePath)))) {
            writer.println("==========================================================================================");
            writer.println("                     URBAN WILDLIFE RESCUE COORDINATION REPORT                            ");
            writer.println("==========================================================================================");
            writer.printf("Total Incidents Logged: %d%n%n", incidents.size());

            writer.printf("%-10s | %-20s | %-12s | %-6s | %-9s | %-10s | %-20s%n",
                    "ID", "Location", "Condition", "Score", "Priority", "Status", "Assigned Team");
            writer.println("------------------------------------------------------------------------------------------");

            for (RescueIncident inc : incidents) {
                String team = (inc.getAssignedTeam() != null) ? inc.getAssignedTeam().getTeamName() : "PENDING";
                String cond = (inc.getCondition() != null) ? inc.getCondition().name() : "N/A";

                writer.printf("%-10s | %-20s | %-12s | %-6d | %-9s | %-10s | %-20s%n",
                        inc.getIncidentId(),
                        truncate(inc.getLocation(), 20),
                        cond,
                        inc.getPriorityScore(),
                        inc.getPriorityLevel(),
                        inc.getStatus(),
                        truncate(team, 20));
            }

            writer.println("==========================================================================================");
            writer.println("                                  END                                         ");
            writer.println("==========================================================================================");

        } catch (IOException e) {
            System.err.println("[File IO Error] Failed to generate rescue report: " + e.getMessage());
        }
    }

    private static String truncate(String val, int maxLen) {
        if (val == null) {
            return "N/A";
        }
        return val.length() > maxLen ? val.substring(0, maxLen - 3) + "..." : val;
    }
}