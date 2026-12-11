package AnimalSystem.model;

public class Equipment {
    private String equipmentId;
    private String name;
    private String category;

    public Equipment(String equipmentId, String name, String category) {
        this.equipmentId = equipmentId;
        this.name = name;
        this.category = category;
    }

    public String getEquipmentId() { return equipmentId; }
    public String getName() { return name; }
    public String getCategory() { return category; }
}
