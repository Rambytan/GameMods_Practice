package gamemods;

public class Feedback {
    private int feedbackId;
    private int orderId;
    private String description;
    private String createdAt;
    private String status;

    public Feedback(int feedbackId, int orderId, String description,
                    String createdAt, String status) {
        this.feedbackId = feedbackId;
        this.orderId = orderId;
        this.description = description;
        this.createdAt = createdAt;
        this.status = status;
    }

    public int getFeedbackId() { return feedbackId; }
    public int getOrderId() { return orderId; }
    public String getDescription() { return description; }
    public String getCreatedAt() { return createdAt; }
    public String getStatus() { return status; }
}
