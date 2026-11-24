package AnimalSystem.model;

public class Animal {
    private String animalId;
    private String species;
    private String age;

    public Animal(String animalId, String species, int age){
        this.animalId= animalId;
        this.species=  species;
        this.age="undetermined";
    }

    public String getAnimalId(){
        return animalId;

    }
    public String getSpecies(){
        return species;
    }
    public void setAge(String age){
        this.age= age;
    }

    public String getAge(){
        return age;
    }
}
