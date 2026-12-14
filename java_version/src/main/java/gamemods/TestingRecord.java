package gamemods;

public class TestingRecord {
    private int testingId;
    private int orderId;
    private String testDate;
    private String result;
    private String description;

    public TestingRecord(int testingId, int orderId, String testDate,
                         String result, String description) {
        this.testingId = testingId;
        this.orderId = orderId;
        this.testDate = testDate;
        this.result = result;
        this.description = description;
    }

    public int getTestingId() { return testingId; }
    public int getOrderId() { return orderId; }
    public String getTestDate() { return testDate; }
    public String getResult() { return result; }
    public String getDescription() { return description; }
}
