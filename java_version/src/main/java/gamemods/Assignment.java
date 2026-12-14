package gamemods;

public class Assignment {
    private int assignmentId;
    private int orderId;
    private int employeeId;
    private String taskDescription;

    public Assignment(int assignmentId, int orderId, int employeeId, String taskDescription) {
        this.assignmentId = assignmentId;
        this.orderId = orderId;
        this.employeeId = employeeId;
        this.taskDescription = taskDescription;
    }

    public int getAssignmentId() { return assignmentId; }
    public int getOrderId() { return orderId; }
    public int getEmployeeId() { return employeeId; }
    public String getTaskDescription() { return taskDescription; }
}
