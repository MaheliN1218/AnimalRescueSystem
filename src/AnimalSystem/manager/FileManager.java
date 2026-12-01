package AnimalSystem.manager;

import AnimalSystem.enums.AnimalCondition;
import AnimalSystem.enums.AnimalType;
import AnimalSystem.exception.InvalidIncidentException;
import AnimalSystem.model.Animal;
import AnimalSystem.model.Reporter;
import AnimalSystem.model.RescueIncident;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class FileManager {

    public static int loadIncidentsFromCSV(String filePath, IncidentManager manager) {
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean isHeader = true;

            while ((line = br.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }

                String[] data = line.split(",");
                if (data.length < 5) {
                    continue;
                }

                try {
                    String incidentId = data[0].trim();
                    String species = "Wild Animal";
                    int animalCount = 1;
                    String location = "";
                    boolean isEmergency = false;
                    String conditionStr = "DISPLACED";

                    try {
                        animalCount = Integer.parseInt(data[1].trim());
                        location = data[2].trim();
                        isEmergency = Boolean.parseBoolean(data[3].trim());
                        conditionStr = data[4].trim();
                    } catch (NumberFormatException e) {
                        species = data[1].trim();
                        conditionStr = data[3].trim();
                        location = data[4].trim();
                        if (data.length > 5) {
                            try { animalCount = Integer.parseInt(data[5].trim()); } catch (NumberFormatException ignored) {}
                        }
                        if (data.length > 6) {
                            isEmergency = Boolean.parseBoolean(data[6].trim());
                        }
                    }

                    Reporter reporter = new Reporter("REP-CSV-" + (++count), "CSV Reporter", "0771234567", "csv@rescue.lk", false);
                    RescueIncident incident = new RescueIncident(incidentId, animalCount, location, isEmergency, reporter);

                    try {
                        incident.setCondition(AnimalCondition.valueOf(conditionStr.toUpperCase()));
                    } catch (IllegalArgumentException e) {
                        incident.setCondition(AnimalCondition.DISPLACED);
                    }

                    AnimalType type = AnimalType.MAMMAL;
                    if (species.equalsIgnoreCase("owl") || species.equalsIgnoreCase("duckling") || species.equalsIgnoreCase("bird")) {
                        type = AnimalType.BIRD;
                    }

                    incident.addInvolvedAnimal(new Animal("A-" + incidentId, species, type));
                    manager.registerIncident(incident);

                } catch (InvalidIncidentException e) {
                    System.err.println("[Skip CSV Row] Validation error: " + e.getMessage());
                } catch (Exception e) {
                    System.err.println("[Skip CSV Row] Failed to parse line: " + e.getMessage());
                }
            }
            System.out.println("Done reading file. Loaded " + count + " unique incidents.");
        } catch (IOException e) {
            System.err.println("Error reading CSV file: " + e.getMessage());
        }
        return count;
    }

    public static void saveIncidentToCSV(String filePath, RescueIncident incident) {
        if (incident == null) {
            return;
        }

        File file = new File(filePath);
        boolean writeHeader = !file.exists() || file.length() == 0;

        try (PrintWriter writer = new PrintWriter(new FileWriter(file, true))) {
            if (writeHeader) {
                writer.println("incidentId,animalCount,location,isEmergency,condition");
            }

            String conditionStr = incident.getCondition() != null ? incident.getCondition().name() : "DISPLACED";

            writer.printf("%s,%d,%s,%b,%s%n",
                    incident.getIncidentId(),
                    incident.getAnimalCount(),
                    incident.getLocation(),
                    incident.isEmergency(),
                    conditionStr);

        } catch (IOException e) {
            System.err.println("Failed to append incident to CSV: " + e.getMessage());
        }
    }

    public static void generateRescueReport(String filePath, List<RescueIncident> incidents) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("==================================================");
            writer.println("       URBAN WILDLIFE RESCUE REPORT              ");
            writer.println("==================================================");
            if (incidents == null || incidents.isEmpty()) {
                writer.println("No registered incidents.");
                return;
            }

            for (RescueIncident inc : incidents) {
                String teamStr = inc.getAssignedTeam() != null ? inc.getAssignedTeam().getTeamName() : "PENDING";
                writer.printf("ID: %-10s | Location: %-20s | Animals: %-2d | Status: %-8s | Team: %s%n",
                        inc.getIncidentId(), inc.getLocation(), inc.getAnimalCount(), inc.getStatus(), teamStr);
            }
        } catch (IOException e) {
            System.err.println("Failed to generate rescue report: " + e.getMessage());
        }
    }
}