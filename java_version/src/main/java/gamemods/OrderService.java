package gamemods;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OrderService {
    private static final Map<String, List<String>> TRANSITIONS = Map.of(
        "Новый", List.of("На анализе", "Отклонён"),
        "На анализе", List.of("Ожидает согласования", "Отклонён"),
        "Ожидает согласования", List.of("Принят в работу", "Отклонён"),
        "Принят в работу", List.of("В разработке"),
        "В разработке", List.of("На тестировании"),
        "На тестировании", List.of("В разработке", "На проверке клиента"),
        "На проверке клиента", List.of("На доработке", "Завершён"),
        "На доработке", List.of("В разработке"),
        "Завершён", List.of(),
        "Отклонён", List.of()
    );

    private String required(String value, String field) {
        if (value == null || value.trim().isEmpty())
            throw new IllegalArgumentException("Поле «" + field + "» не должно быть пустым.");
        return value.trim();
    }

    public int addClient(Client client) throws SQLException {
        String sql = "INSERT INTO clients(name,email,contact_info) VALUES(?,?,?)";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, required(client.getName(), "Имя"));
            p.setString(2, required(client.getEmail(), "Email"));
            p.setString(3, client.getContactInfo());
            p.executeUpdate();
            try (ResultSet keys = p.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Не удалось получить ID заказчика.");
    }

    public List<Client> getClients() throws SQLException {
        List<Client> result = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM clients ORDER BY client_id")) {
            while (r.next()) result.add(new Client(r.getInt("client_id"),
                r.getString("name"), r.getString("email"), r.getString("contact_info")));
        }
        return result;
    }

    public int addOrder(int clientId, String title, String game, String description,
                        double cost, String deadline) throws SQLException {
        required(title, "Название");
        required(description, "Описание");
        if (!game.equals("Minecraft") && !game.equals("Terraria"))
            throw new IllegalArgumentException("Игра должна быть Minecraft или Terraria.");
        if (cost < 0) throw new IllegalArgumentException("Стоимость не может быть отрицательной.");
        String sql = """
            INSERT INTO orders(client_id,title,game,description,estimated_cost,deadline)
            VALUES(?,?,?,?,?,?)
            """;
        try (Connection c = DatabaseManager.getConnection()) {
            try (PreparedStatement check = c.prepareStatement(
                    "SELECT 1 FROM clients WHERE client_id=?")) {
                check.setInt(1, clientId);
                try (ResultSet r = check.executeQuery()) {
                    if (!r.next()) throw new IllegalArgumentException("Заказчик не найден.");
                }
            }
            try (PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                p.setInt(1, clientId); p.setString(2, title.trim()); p.setString(3, game);
                p.setString(4, description.trim()); p.setDouble(5, cost);
                p.setString(6, deadline == null ? "" : deadline.trim());
                p.executeUpdate();
                try (ResultSet keys = p.getGeneratedKeys()) {
                    if (keys.next()) return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Не удалось получить ID заказа.");
    }

    public List<ProjectOrder> getOrders() throws SQLException {
        List<ProjectOrder> result = new ArrayList<>();
        String sql = """
            SELECT o.*, c.name AS client_name FROM orders o
            JOIN clients c ON c.client_id=o.client_id ORDER BY o.order_id
            """;
        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) result.add(mapOrder(r));
        }
        return result;
    }

    public ProjectOrder findOrder(int id) throws SQLException {
        String sql = """
            SELECT o.*, c.name AS client_name FROM orders o
            JOIN clients c ON c.client_id=o.client_id WHERE o.order_id=?
            """;
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? mapOrder(r) : null;
            }
        }
    }

    private ProjectOrder mapOrder(ResultSet r) throws SQLException {
        return new ProjectOrder(r.getInt("order_id"), r.getInt("client_id"),
            r.getString("title"), r.getString("game"), r.getString("description"),
            r.getDouble("estimated_cost"), r.getString("deadline"),
            r.getString("status"), r.getString("client_name"));
    }

    public void changeStatus(int orderId, String newStatus) throws SQLException {
        ProjectOrder order = findOrder(orderId);
        if (order == null) throw new IllegalArgumentException("Заказ не найден.");
        List<String> allowed = TRANSITIONS.getOrDefault(order.getStatus(), List.of());
        if (!allowed.contains(newStatus))
            throw new IllegalArgumentException("Переход «" + order.getStatus() + "» → «"
                + newStatus + "» запрещён. Допустимо: " + String.join(", ", allowed));
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement p = c.prepareStatement(
                 "UPDATE orders SET status=? WHERE order_id=?")) {
            p.setString(1, newStatus); p.setInt(2, orderId); p.executeUpdate();
        }
    }

    public int addRequirement(int orderId, String description, String type) throws SQLException {
        required(description, "Требование"); required(type, "Тип требования");
        String sql = "INSERT INTO requirements(order_id,description,requirement_type) VALUES(?,?,?)";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            p.setInt(1, orderId); p.setString(2, description.trim()); p.setString(3, type.trim());
            p.executeUpdate();
            try (ResultSet k = p.getGeneratedKeys()) { if (k.next()) return k.getInt(1); }
        }
        throw new SQLException("Не удалось сохранить требование.");
    }

    public int addEmployee(Employee employee) throws SQLException {
        String sql = "INSERT INTO employees(name,role,contact_info) VALUES(?,?,?)";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, required(employee.getName(), "Имя"));
            p.setString(2, required(employee.getRole(), "Роль"));
            p.setString(3, employee.getContactInfo());
            p.executeUpdate();
            try (ResultSet k = p.getGeneratedKeys()) { if (k.next()) return k.getInt(1); }
        }
        throw new SQLException("Не удалось сохранить сотрудника.");
    }

    public List<Employee> getEmployees() throws SQLException {
        List<Employee> result = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM employees ORDER BY employee_id")) {
            while (r.next()) result.add(new Employee(r.getInt("employee_id"),
                r.getString("name"), r.getString("role"), r.getString("contact_info")));
        }
        return result;
    }

    public void assignEmployee(int orderId, int employeeId, String task) throws SQLException {
        required(task, "Задача");
        String sql = "INSERT INTO assignments(order_id,employee_id,task_description) VALUES(?,?,?)";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, orderId); p.setInt(2, employeeId); p.setString(3, task.trim());
            p.executeUpdate();
        }
    }

    public void addTesting(int orderId, String result, String description) throws SQLException {
        required(result, "Результат тестирования");
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement p = c.prepareStatement(
                 "INSERT INTO testing(order_id,result,description) VALUES(?,?,?)")) {
            p.setInt(1, orderId); p.setString(2, result.trim());
            p.setString(3, description == null ? "" : description.trim()); p.executeUpdate();
        }
    }

    public void addFeedback(int orderId, String description) throws SQLException {
        required(description, "Замечание");
        try (Connection c = DatabaseManager.getConnection()) {
            String status;
            try (PreparedStatement p = c.prepareStatement(
                    "SELECT status FROM orders WHERE order_id=?")) {
                p.setInt(1, orderId);
                try (ResultSet r = p.executeQuery()) {
                    if (!r.next()) throw new IllegalArgumentException("Заказ не найден.");
                    status = r.getString("status");
                }
            }
            try (PreparedStatement p = c.prepareStatement(
                    "INSERT INTO feedback(order_id,description) VALUES(?,?)")) {
                p.setInt(1, orderId); p.setString(2, description.trim()); p.executeUpdate();
            }
            if (status.equals("На проверке клиента")) {
                try (PreparedStatement p = c.prepareStatement(
                        "UPDATE orders SET status='На доработке' WHERE order_id=?")) {
                    p.setInt(1, orderId); p.executeUpdate();
                }
            }
        }
    }
}
