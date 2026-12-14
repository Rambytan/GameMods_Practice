package gamemods;

public class ProjectOrder {
    private int orderId;
    private int clientId;
    private String title;
    private String game;
    private String description;
    private double estimatedCost;
    private String deadline;
    private String status;
    private String clientName;

    public ProjectOrder(int orderId, int clientId, String title, String game,
                        String description, double estimatedCost, String deadline,
                        String status, String clientName) {
        this.orderId = orderId;
        this.clientId = clientId;
        this.title = title;
        this.game = game;
        this.description = description;
        this.estimatedCost = estimatedCost;
        this.deadline = deadline;
        this.status = status;
        this.clientName = clientName;
    }

    public int getOrderId() { return orderId; }
    public int getClientId() { return clientId; }
    public String getTitle() { return title; }
    public String getGame() { return game; }
    public String getDescription() { return description; }
    public double getEstimatedCost() { return estimatedCost; }
    public String getDeadline() { return deadline; }
    public String getStatus() { return status; }
    public String getClientName() { return clientName; }

    @Override
    public String toString() {
        return "#" + orderId + " | " + title + " | " + game + " | "
                + clientName + " | " + status + " | " + estimatedCost;
    }
}
