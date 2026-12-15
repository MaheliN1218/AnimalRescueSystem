package AnimalSystem;

import AnimalSystem.enums.*;
import AnimalSystem.exception.*;
import AnimalSystem.manager.*;
import AnimalSystem.model.*;
import AnimalSystem.service.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

public class Test {
    public static void main(String[] args) throws Exception {
        System.out.println("\n--- Model tests ---");
        testModel();
        System.out.println("\n--- Priority tests ---");
        testPriority();
        System.out.println("\n--- Matching tests ---");
        testMatching();
        System.out.println("\n--- Manager tests ---");
        testManager();
        System.out.println("\n--- File tests ---");
        testFile();
        System.out.println("\nFINAL TOTAL");
        summary();
        if (failed > 0) throw new AssertionError("Some tests failed");
    }

    static int passed, failed;
    static void check(String name, boolean result) {
        if (result) passed++; else failed++;
        System.out.println((result ? "PASS: " : "FAIL: ") + name);
    }
    interface Action { void run() throws Exception; }
    static void expect(String name, Class<? extends Exception> type, Action action) {
        try { action.run(); check(name, false); }
        catch (Exception e) { check(name, type.isInstance(e)); }
    }
    static RescueIncident incident(String id, int count, String location, boolean emergency, AnimalCondition condition) throws Exception {
        RescueIncident i = new RescueIncident(id, count, location, emergency, new Reporter("R-1", "Test Reporter", "0771234567", false));
        i.setCondition(condition);
        i.addInvolvedAnimal(new Animal("A-1", "Eagle", AnimalType.BIRD));
        return i;
    }
    static RescueTeam team(String id, int capacity) {
        RescueTeam t = new RescueTeam(id, "Test Team", capacity, TeamStatus.AVAILABLE);
        t.addSupportedAnimalType(AnimalType.BIRD);
        t.addSkill("first aid");
        t.addEquipment(new Equipment("E-1", "Net", "General"));
        return t;
    }
    static void summary() { System.out.println("Passed: " + passed + " Failed: " + failed); }


    private static void testModel() throws Exception {
        Animal a = new Animal("A-1", "Eagle", AnimalType.BIRD);
        check("Default age", a.getAge().equals("undetermined"));
        a.setAge("Adult"); check("Set age", a.getAge().equals("Adult"));
        check("Blank age", new Animal("A-2", "Dog", AnimalType.MAMMAL, " ").getAge().equals("undetermined"));
        Equipment e = new Equipment("E-1", "Net", "General");
        check("Equipment getters", e.getEquipmentId().equals("E-1") && e.getName().equals("Net") && e.getCategory().equals("General"));
        Reporter r = new Reporter("R-1", "Test", "0771234567", false);
        r.setStaff(true); check("Reporter staff flag", r.isStaff());
        User u = r; check("Polymorphic contact details", u.getContactDetails().contains("0771234567"));
        TeamMember m = new TeamMember("M-1", "Test", "0771234567", "Handling");
        m.setExpertise("First aid"); check("Member expertise", m.getExpertise().equals("First aid"));
        for (String phone : new String[]{null, "123", "12345678901"}) expect("Invalid member phone " + phone, InvalidIncidentException.class, () -> new TeamMember("M-1", "Test", phone, "Handling"));
        for (String id : new String[]{null, "", "T-0", "T-01", "TEAM-1", "T--1"}) expect("Invalid team ID " + id, IllegalArgumentException.class, () -> team(id, 1));
        RescueTeam t = team("T-1", 1);
        t.addSkill(" FIRST AID "); t.addSkill(null); t.addSkill(" ");
        check("Unique normalized skills", t.getRescueSkills().size() == 1 && t.hasSkill("FIRST AID"));
        check("Equipment case insensitive", t.hasEquipment(" net "));
        check("Null equipment/skill lookup", !t.hasEquipment(null) && !t.hasSkill(null));
        t.addMember(m); check("Member added", t.getMembers().contains(m));
        t.assignIncident("INC-1"); t.assignIncident("INC-1");
        check("Capacity and duplicate assignment", !t.isAvailable() && t.getStatus() == TeamStatus.ASSIGNED && t.getOngoingIncidents().size()==1);
        t.completeIncident("INC-1"); check("Capacity released", t.isAvailable() && t.getStatus()==TeamStatus.AVAILABLE);
        t.setStatus(TeamStatus.UNAVAILABLE); check("Unavailable team", !t.isAvailable());
        expect("Read-only members", UnsupportedOperationException.class, () -> t.getMembers().clear());
        RescueIncident i = incident("INC-1",1,"park",false,AnimalCondition.INJURED);
        check("Initial status", i.getStatus()==IncidentStatus.REPORTED && i.isPending());
        check("No equipment", i.getRequiredEquipment()==null);
        i.addToolsNeeded(e); i.addToolsNeeded(new Equipment("E-2","Cage","General"));
        check("Equipment description", i.getRequiredEquipment().equals("Net, Cage"));
        expect("Read-only animals", UnsupportedOperationException.class, () -> i.getInvolvedAnimals().clear());
        boolean[][] allowed = {{true,true,false,false,false,true},{false,true,true,false,false,true},{false,true,true,true,false,true},{false,false,false,true,true,true},{false,false,false,false,true,false},{false,false,false,false,false,true}};
        IncidentStatus[] states = IncidentStatus.values();
        for(int x=0;x<states.length;x++) for(int y=0;y<states.length;y++) check("Transition " + states[x]+" -> "+states[y], states[x].canTransitionTo(states[y])==allowed[x][y]);
        for(IncidentStatus s:states) check("Terminal " + s, s.isTerminal()==(s==IncidentStatus.RESOLVED || s==IncidentStatus.CANCELLED));

    }


    static void score(int count,String location,boolean emergency,AnimalCondition condition,int expected,PriorityLevel level) throws Exception {
        RescueIncident i=incident("INC-1",count,location,emergency,condition);
        new PriorityScoreCalculator().evaluate(i);
        check("Score " + expected + " / " + level, i.getPriorityScore()==expected && i.getPriorityLevel()==level);
    }
    private static void testPriority() throws Exception {
        score(1,"home",false,AnimalCondition.DISPLACED,15,PriorityLevel.LOW);
        score(1,"home",false,AnimalCondition.ABANDONED,20,PriorityLevel.LOW);
        score(1,"home",false,AnimalCondition.TRAPPED,30,PriorityLevel.MEDIUM);
        score(1,"home",false,AnimalCondition.INJURED,35,PriorityLevel.MEDIUM);
        score(1,"park",false,AnimalCondition.DISPLACED,20,PriorityLevel.LOW);
        score(2,"park",false,AnimalCondition.DISPLACED,25,PriorityLevel.MEDIUM);
        score(1,"highway",false,AnimalCondition.INJURED,50,PriorityLevel.HIGH);
        score(1,"highway",true,AnimalCondition.INJURED,75,PriorityLevel.CRITICAL);
        score(20,"highway",true,AnimalCondition.INJURED,95,PriorityLevel.CRITICAL);
        score(1,null,false,AnimalCondition.DISPLACED,10,PriorityLevel.LOW);
        score(1," ",false,AnimalCondition.DISPLACED,10,PriorityLevel.LOW);
        score(1,"HIGHWAY",false,AnimalCondition.DISPLACED,30,PriorityLevel.MEDIUM);
        PriorityScoreCalculator c=new PriorityScoreCalculator();
        expect("Null incident",InvalidIncidentException.class,()->c.evaluate(null));
        expect("Zero animals",InvalidIncidentException.class,()->c.evaluate(incident("INC-1",0,"home",false,AnimalCondition.INJURED)));
        expect("Null condition",InvalidIncidentException.class,()->c.evaluate(incident("INC-1",1,"home",false,null)));

    }


    private static void testMatching() throws Exception {
        RescueIncident i=incident("INC-1",1,"home",false,AnimalCondition.INJURED);
        i.addToolsNeeded(new Equipment("E-1","Net","Required"));
        RescueTeam good=team("T-1",2), busy=team("T-2",2), full=team("T-3",1), unavailable=team("T-4",2);
        busy.assignIncident("INC-9"); full.assignIncident("INC-9"); unavailable.setStatus(TeamStatus.UNAVAILABLE);
        RescueTeam wrongType=new RescueTeam("T-5","Wrong",2,TeamStatus.AVAILABLE); wrongType.addSkill("first aid"); wrongType.addEquipment(new Equipment("E-1","Net","General"));
        RescueTeam noSkill=new RescueTeam("T-6","No skill",2,TeamStatus.AVAILABLE); noSkill.addSupportedAnimalType(AnimalType.BIRD); noSkill.addEquipment(new Equipment("E-1","Net","General"));
        RescueTeam noEquipment=new RescueTeam("T-7","No tools",2,TeamStatus.AVAILABLE); noEquipment.addSupportedAnimalType(AnimalType.BIRD); noEquipment.addSkill("first aid");
        check("Filter and rank",TeamMatcher.findSuitableTeams(i,List.of(busy,full,unavailable,wrongType,noSkill,noEquipment,good)).equals(List.of(good,busy)));
        for(RescueTeam t:List.of(full,unavailable,wrongType,noSkill,noEquipment)) check("Reject "+t.getTeamId(),TeamMatcher.findSuitableTeams(i,List.of(t)).isEmpty());
        check("Null incident",TeamMatcher.findSuitableTeams(null,List.of(good)).isEmpty());
        check("Null team list",TeamMatcher.findSuitableTeams(i,null).isEmpty());
        check("Empty list",TeamMatcher.findSuitableTeams(i,List.of()).isEmpty());
        String[] skills={"first aid","extraction","relocation","handling"}; int n=0;
        for(AnimalCondition condition:AnimalCondition.values()) {
            i.setCondition(condition); RescueTeam t=new RescueTeam("T-8","Skill",1,TeamStatus.AVAILABLE); t.addSupportedAnimalType(AnimalType.BIRD); t.addEquipment(new Equipment("E-1","Net","General")); t.addSkill(skills[n++]);
            check("Required skill "+condition,TeamMatcher.findSuitableTeams(i,List.of(t)).size()==1);
        }

    }


    private static void testManager() throws Exception {
        IncidentManager m=new IncidentManager();
        check("Empty manager",m.getAllIncidents().isEmpty() && m.getAllTeams().isEmpty());
        check("First ID",m.nextIncidentId().equals("INC-1"));
        RescueIncident i=incident("INC-10",1,"highway",true,AnimalCondition.INJURED);
        m.registerIncident(i); check("Register incident",m.getIncident("INC-10")==i && i.getStatus()==IncidentStatus.PENDING);
        check("ID follows loaded maximum",m.nextIncidentId().equals("INC-11"));
        expect("Duplicate incident",InvalidIncidentException.class,()->m.registerIncident(i));
        expect("Null incident",InvalidIncidentException.class,()->m.registerIncident(null));
        for(String id:new String[]{null,""," "}) expect("Empty ID",InvalidIncidentException.class,()->m.registerIncident(incident(id,1,"home",false,AnimalCondition.INJURED)));
        for(int n:new int[]{0,-1}) expect("Invalid count",InvalidIncidentException.class,()->m.registerIncident(incident("INC-2",n,"home",false,AnimalCondition.INJURED)));
        for(String loc:new String[]{null,""," "}) expect("Invalid location",InvalidIncidentException.class,()->m.registerIncident(incident("INC-2",1,loc,false,AnimalCondition.INJURED)));
        for(String phone:new String[]{null,"123","12345678901"}) expect("Invalid reporter phone",InvalidIncidentException.class,()->m.registerIncident(new RescueIncident("INC-2",1,"home",false,new Reporter("R-2","Test",phone,false))));
        RescueIncident low=incident("INC-2",1,"home",false,AnimalCondition.DISPLACED); m.registerIncident(low);
        check("Priority sorting",m.getAllIncidents().get(0)==i);
        low.setCondition(AnimalCondition.INJURED); m.recalculatePrioritiesConcurrently(); check("Recalculation",low.getPriorityScore()==35);
        RescueTeam t=team("T-1",1); m.registerTeam(t);
        expect("Duplicate team",InvalidIncidentException.class,()->m.registerTeam(t));
        expect("Null team",InvalidIncidentException.class,()->m.registerTeam(null));
        expect("Zero capacity",InvalidIncidentException.class,()->m.registerTeam(team("T-2",0)));
        expect("Blank team name",InvalidIncidentException.class,()->m.registerTeam(new RescueTeam("T-2"," ",1,TeamStatus.AVAILABLE)));
        check("Concurrent matching",m.findSuitableTeamsConcurrently(i).contains(t));
        check("Null matching",m.findSuitableTeamsConcurrently(null).isEmpty());
        expect("Missing incident",TeamAssignException.class,()->m.assignTeamToIncident("missing",t));
        expect("Null assignment team",TeamAssignException.class,()->m.assignTeamToIncident("INC-10",null));
        expect("Unsuitable team",TeamAssignException.class,()->m.assignTeamToIncident("INC-10",new RescueTeam("T-3","Other",1,TeamStatus.AVAILABLE)));
        RescueCoordinator c=new RescueCoordinator("C-1","Test","0771234567");
        expect("Unlinked coordinator",TeamAssignException.class,()->c.assignTeam("INC-10","T-1"));
        expect("Unlinked status update",InvalidIncidentException.class,()->c.updateIncidentStatus("INC-10",IncidentStatus.CANCELLED));
        c.setIncidentManager(m);
        expect("Missing team",TeamAssignException.class,()->c.assignTeam("INC-10","T-9"));
        check("Assignment",c.assignTeam("INC-10","T-1") && i.getAssignedTeam()==t && !t.isAvailable());
        expect("Repeated assignment",TeamAssignException.class,()->m.assignTeamToIncident("INC-10",t));
        expect("Full team",TeamAssignException.class,()->m.assignTeamToIncident("INC-2",t));
        expect("Invalid transition",InvalidIncidentException.class,()->m.updateIncidentStatus("INC-10",IncidentStatus.RESOLVED));
        check("Return to pending",m.updateIncidentStatus("INC-10",IncidentStatus.PENDING) && i.getAssignedTeam()==null && t.isAvailable());
        c.assignTeam("INC-10","T-1");
        check("In progress",c.updateIncidentStatus("INC-10",IncidentStatus.IN_PROGRESS));
        check("Resolved releases team",c.updateIncidentStatus("INC-10",IncidentStatus.RESOLVED) && t.isAvailable());
        check("Cancel pending",m.updateIncidentStatus("INC-2",IncidentStatus.CANCELLED));
        check("No pending incidents",m.getAllPendingIncidents().isEmpty());
        check("Unknown status target",!m.updateIncidentStatus("missing",IncidentStatus.PENDING));
        expect("Null status",InvalidIncidentException.class,()->m.updateIncidentStatus("INC-10",null));
        List<CompletableFuture<String>> jobs=new ArrayList<>();
        for(int j=0;j<100;j++) jobs.add(CompletableFuture.supplyAsync(m::nextIncidentId));
        Set<String> ids=new HashSet<>(); for(CompletableFuture<String> job:jobs) ids.add(job.join());
        check("100 concurrent IDs unique",ids.size()==100);

    }


    private static void testFile() throws Exception {
        Path dir=Files.createTempDirectory("wildlife-test-");
        try {
            String incidents=dir.resolve("incidents.csv").toString(), teams=dir.resolve("teams.csv").toString(), report=dir.resolve("report.txt").toString();
            IncidentManager m=new IncidentManager();
            check("Missing incidents file",FileManager.loadIncidentsFromCSV(incidents,m)==0);
            check("Missing teams file",FileManager.loadTeamsFromCSV(teams,m)==0);
            RescueTeam t=team("T-1",2); t.addMember(new TeamMember("M-1","Test","0771234567","First aid")); m.registerTeam(t);
            RescueIncident i=incident("INC-1",1,"Park, near \"gate\"",false,AnimalCondition.INJURED); i.addToolsNeeded(new Equipment("E-1","Net","Required")); m.registerIncident(i); m.assignTeamToIncident("INC-1",t);
            check("Save incidents",FileManager.saveAllIncidentsToCSV(incidents,m.getAllIncidents()));
            FileManager.saveAllTeamsToCSV(teams,m.getAllTeams()); check("Save teams",Files.exists(Path.of(teams)));
            IncidentManager loaded=new IncidentManager();
            check("Load teams",FileManager.loadTeamsFromCSV(teams,loaded)==1);
            check("Load incidents",FileManager.loadIncidentsFromCSV(incidents,loaded)==1);
            RescueIncident copy=loaded.getIncident("INC-1");
            check("CSV quotes and commas",copy!=null && copy.getLocation().equals(i.getLocation()));
            check("Restore assignment",copy!=null && copy.getAssignedTeam()==loaded.getTeam("T-1") && copy.getStatus()==IncidentStatus.ASSIGNED && loaded.getTeam("T-1").getOngoingIncidents().contains("INC-1"));
            check("Restore equipment and skills",loaded.getTeam("T-1").hasEquipment("Net") && loaded.getTeam("T-1").hasSkill("first aid"));
            FileManager.generateRescueReport(report,m.getAllIncidents());
            String content=Files.readString(Path.of(report)); check("Report sections",content.contains("SECTION 1") && content.contains("SECTION 2") && content.contains("SECTION 3") && content.contains("INC-1"));
            Files.writeString(Path.of(incidents),"header\n\ninvalid\nINC-2,abc,home,false,INJURED\n");
            check("Malformed incident rows",FileManager.loadIncidentsFromCSV(incidents,new IncidentManager())==0);
            Files.writeString(Path.of(teams),"header\n\ninvalid\nT-0,Test,1,AVAILABLE\n");
            check("Malformed team rows",FileManager.loadTeamsFromCSV(teams,new IncidentManager())==0);
            check("Invalid save path",!FileManager.saveAllIncidentsToCSV(dir.resolve("missing/x.csv").toString(),List.of()));
            check("Empty incident save",FileManager.saveAllIncidentsToCSV(incidents,List.of()));
            check("Header-only load",FileManager.loadIncidentsFromCSV(incidents,new IncidentManager())==0);
        } finally {
            try(var paths=Files.walk(dir)) { for(Path p:paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(p); }
        }

    }

}
