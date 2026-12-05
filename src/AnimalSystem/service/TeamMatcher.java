package AnimalSystem.service;

import AnimalSystem.enums.AnimalCondition;
import AnimalSystem.enums.AnimalType;
import AnimalSystem.model.Animal;
import AnimalSystem.model.Equipment;
import AnimalSystem.model.RescueIncident;
import AnimalSystem.model.RescueTeam;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TeamMatcher {
    public static List<RescueTeam> findSuitableTeams(RescueIncident incident, List<RescueTeam> allTeams) {
        List<RescueTeam> suitable = new ArrayList<>();
        if (incident == null || allTeams == null) return suitable;

        Animal animal = incident.getInvolvedAnimals().isEmpty() ? null : incident.getInvolvedAnimals().get(0);
        AnimalType requiredType = (animal != null) ? animal.getType() : null;
        List<String> requiredSkills = getRequiredSkillsForCondition(incident.getCondition());

        for (RescueTeam team : allTeams) {
            if (!team.isAvailable()) continue;
            if (requiredType != null && !team.getSupportedAnimalTypes().contains(requiredType)) continue;

            // Equipment capability check
            boolean hasRequiredEquipment = true;
            for (Equipment required : incident.getToolsNeeded()) {
                if (!team.hasEquipment(required.getName())) {
                    hasRequiredEquipment = false;
                    break;
                }
            }
            if (!hasRequiredEquipment) continue;

            // Rescue skill check
            boolean hasRequiredSkills = true;
            for (String reqSkill : requiredSkills) {
                if (!team.hasSkill(reqSkill)) {
                    hasRequiredSkills = false;
                    break;
                }
            }
            if (!hasRequiredSkills) continue;

            suitable.add(team);
        }

        // Rank teams by workload (teams with fewer active incidents first)
        suitable.sort(Comparator.comparingInt(t -> t.getOngoingIncidents().size()));
        return suitable;
    }

    private static List<String> getRequiredSkillsForCondition(AnimalCondition condition) {
        List<String> skills = new ArrayList<>();
        if (condition == null) return skills;
        switch (condition) {
            case TRAPPED -> skills.add("extraction");
            case INJURED -> skills.add("first aid");
            case ABANDONED -> skills.add("relocation");
            case DISPLACED -> skills.add("handling");
        }
        return skills;
    }
}