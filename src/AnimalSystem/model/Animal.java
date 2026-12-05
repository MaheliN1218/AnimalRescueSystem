package AnimalSystem.model;

import AnimalSystem.enums.AnimalType;

public class Animal {
    private String animalId;
    private String species;
    private AnimalType type;
    private String age;

    public Animal(String animalId, String species, AnimalType type) {
        this.animalId = animalId;
        this.species = species;
        this.type = type;
        this.age = "undetermined";
    }

    public Animal(String animalId, String species, AnimalType type, String age) {
        this.animalId = animalId;
        this.species = species;
        this.type = type;
        this.age = (age != null && !age.isBlank()) ? age : "undetermined";
    }

    public String getAnimalId() { return animalId; }
    public String getSpecies() { return species; }
    public AnimalType getType() { return type; }

    public String getAge() { return age; }
    public void setAge(String age) { this.age = age; }
}
