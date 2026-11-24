package AnimalSystem.model;

public class Animal {
    private String animalId;
    private String species;
    private int age;

    public Animal(String animalId, String species, int age){
        this.animalId= animalId;
        this.species=  species;
        this.age= age;
    }

    public String getAnimalId(){
        return animalId;

    }
    public String getSpecies(){
        return species;
    }

    public int age(){
        return age;
    }
}
