package gamemods;

public class Requirement {
    private int requirementId;
    private int orderId;
    private String description;
    private String type;

    public Requirement(int requirementId, int orderId, String description, String type) {
        this.requirementId = requirementId;
        this.orderId = orderId;
        this.description = description;
        this.type = type;
    }

    public int getRequirementId() { return requirementId; }
    public int getOrderId() { return orderId; }
    public String getDescription() { return description; }
    public String getType() { return type; }
}
