package AnimalSystem.service;

import AnimalSystem.enums.AnimalType;
import AnimalSystem.model.Animal;
import AnimalSystem.model.Equipment;
import AnimalSystem.model.RescueIncident;
import AnimalSystem.model.RescueTeam;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class TeamMatcher {

    public static List<RescueTeam> findSuitableTeams(RescueIncident incident, List<RescueTeam> availableTeams) {
        List<RescueTeam> suitableTeams = new ArrayList<>();

        if (incident == null || availableTeams == null || availableTeams.isEmpty()) {
            return suitableTeams;
        }

        List<String> requiredSkills = determineRequiredSkills(incident);

        for (RescueTeam team : availableTeams) {
            if (team == null || team.isAvailable() == false) {
                continue;
            }

            boolean supportsAnimals = true;
            for (Animal animal : incident.getInvolvedAnimals()) {
                boolean hasSupportedTypesConfigured = team.getSupportedAnimalTypes().isEmpty() == false;
                boolean containsCurrentType = team.getSupportedAnimalTypes().contains(animal.getType());

                if (hasSupportedTypesConfigured && containsCurrentType == false) {
                    supportsAnimals = false;
                    break;
                }
            }
            if (supportsAnimals == false) {
                continue;
            }

            // Check if team has at least primary animal handling skill or primary required skill
            if (hasMatchingSkill(team, requiredSkills) == false) {
                continue;
            }

            boolean hasRequiredEquipment = true;
            for (Equipment tool : incident.getToolsNeeded()) {
                if (team.hasEquipment(tool.getName()) == false) {
                    hasRequiredEquipment = false;
                    break;
                }
            }
            if (hasRequiredEquipment == false) {
                continue;
            }

            suitableTeams.add(team);
        }

        return suitableTeams;
    }

    private static List<String> determineRequiredSkills(RescueIncident incident) {
        List<String> skills = new ArrayList<>();

        for (Animal animal : incident.getInvolvedAnimals()) {
            if (animal == null || animal.getType() == null) {
                continue;
            }

            AnimalType type = animal.getType();
            if (type == AnimalType.REPTILE && skills.contains("Reptile Handling") == false) {
                skills.add("Reptile Handling");
            } else if (type == AnimalType.BIRD && skills.contains("Bird Handling") == false) {
                skills.add("Bird Handling");
            } else if (type == AnimalType.MAMMAL && skills.contains("Large Animal Handling") == false) {
                skills.add("Large Animal Handling");
            }
        }

        String location = incident.getLocation();
        if (location != null && location.isBlank() == false) {
            String loc = location.toLowerCase();
            if ((loc.contains("river") || loc.contains("canal") || loc.contains("well"))
                    && skills.contains("Water Rescue") == false) {
                skills.add("Water Rescue");
            }
            if ((loc.contains("roof") || loc.contains("tree") || loc.contains("cliff"))
                    && skills.contains("Tree/Rope Climbing") == false) {
                skills.add("Tree/Rope Climbing");
            }
        }

        return skills;
    }

    private static boolean hasMatchingSkill(RescueTeam team, List<String> requiredSkills) {
        if (requiredSkills.isEmpty()) {
            return true;
        }

        Set<String> teamSkills = team.getRescueSkills();
        if (teamSkills == null || teamSkills.isEmpty()) {
            return false;
        }

        // Returns true if team possesses at least one of the core required skills (e.g. animal handling)
        for (String req : requiredSkills) {
            for (String ts : teamSkills) {
                if (ts.equalsIgnoreCase(req)) {
                    return true;
                }
            }
        }

        return false;
    }
}