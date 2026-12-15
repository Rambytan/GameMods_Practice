
package gamemods;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Автоматические проверки OrderService без JUnit.
 * Запуск через main() в IntelliJ IDEA.
 */
public class OrderServiceTest {

    private static OrderService service;

    @FunctionalInterface
    private interface TestCase {
        void run() throws Exception;
    }

    public static void main(String[] args) throws Exception {
        runTest("Регистрация заказчика", OrderServiceTest::testAddClient);
        runTest("Пустое имя заказчика", OrderServiceTest::testEmptyClientName);
        runTest("Создание заказа", OrderServiceTest::testAddOrder);
        runTest("Недопустимая игра", OrderServiceTest::testInvalidGame);
        runTest("Отрицательная стоимость", OrderServiceTest::testNegativeCost);
        runTest("Неизвестный заказчик", OrderServiceTest::testUnknownClient);
        runTest("Поиск несуществующего заказа", OrderServiceTest::testUnknownOrder);
        runTest("Допустимое изменение статуса", OrderServiceTest::testValidStatus);
        runTest("Запрет недопустимого статуса", OrderServiceTest::testInvalidStatus);
        runTest("Добавление требования", OrderServiceTest::testAddRequirement);
        runTest("Добавление сотрудника", OrderServiceTest::testAddEmployee);
        runTest("Назначение сотрудника", OrderServiceTest::testAssignment);
        runTest("Добавление тестирования", OrderServiceTest::testAddTesting);
        runTest("Добавление замечания", OrderServiceTest::testAddFeedback);
        runTest("Перевод заказа на доработку", OrderServiceTest::testFeedbackChangesStatus);
        runTest("Пустое замечание", OrderServiceTest::testEmptyFeedback);

        System.out.println("\nВсе 16 проверок успешно завершены.");
    }

    private static void runTest(String name, TestCase test) throws Exception {
        String previousUrl = System.getProperty("gamemods.db.url");
        Path directory = Files.createTempDirectory("gamemods-test-");

        Path database = directory.resolve("test.db");

        System.setProperty(
                "gamemods.db.url",
                "jdbc:sqlite:" + database.toAbsolutePath()
        );

        try {
            DatabaseManager.initialize();
            service = new OrderService();

            test.run();

            System.out.println("[PASS] " + name);

        } catch (Throwable error) {
            System.out.println("[FAIL] " + name + " — " + error.getMessage());
            error.printStackTrace(System.out);

            throw new AssertionError("Тест не пройден: " + name, error);

        } finally {
            if (previousUrl == null) {
                System.clearProperty("gamemods.db.url");
            } else {
                System.setProperty("gamemods.db.url", previousUrl);
            }

            try (var files = Files.walk(directory)) {
                files.sorted((a, b) -> b.compareTo(a)).forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (Exception ignored) {
                    }
                });
            }
        }
    }

    private static int createClient() throws Exception {
        return service.addClient(
                new Client(
                        "Тестовый заказчик",
                        "test@example.com",
                        "Контакты"
                )
        );
    }

    private static int createOrder() throws Exception {
        return service.addOrder(
                createClient(),
                "Тестовый мод",
                "Minecraft",
                "Добавление нового предмета",
                1500.0,
                "2026-12-30"
        );
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void expectException(
            Class<? extends Throwable> type,
            TestCase action
    ) throws Exception {

        try {
            action.run();
        } catch (Throwable error) {
            if (type.isInstance(error)) {
                return;
            }

            throw new AssertionError(
                    "Ожидалось исключение " + type.getSimpleName(),
                    error
            );
        }

        throw new AssertionError(
                "Ожидалось исключение " + type.getSimpleName()
        );
    }

    private static int countRows(String table, int orderId)
            throws Exception {

        String sql = "SELECT COUNT(*) FROM " + table
                + " WHERE order_id=?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, orderId);

            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }

    private static void testAddClient() throws Exception {
        int id = createClient();

        check(id > 0, "ID заказчика должен быть положительным");
        check(service.getClients().size() == 1,
                "Заказчик не сохранён");

        check(
                "Тестовый заказчик".equals(
                        service.getClients().get(0).getName()
                ),
                "Имя заказчика не совпадает"
        );
    }

    private static void testEmptyClientName() throws Exception {
        expectException(
                IllegalArgumentException.class,
                () -> service.addClient(
                        new Client("  ", "test@example.com", "")
                )
        );
    }

    private static void testAddOrder() throws Exception {
        int id = createOrder();

        ProjectOrder order = service.findOrder(id);

        check(order != null, "Заказ не найден");
        check("Тестовый мод".equals(order.getTitle()),
                "Неверное название");
        check("Minecraft".equals(order.getGame()),
                "Неверная игра");
        check("Новый".equals(order.getStatus()),
                "Неверный начальный статус");
        check(
                Math.abs(order.getEstimatedCost() - 1500.0) < 0.001,
                "Неверная стоимость"
        );
    }

    private static void testInvalidGame() throws Exception {
        int clientId = createClient();

        expectException(
                IllegalArgumentException.class,
                () -> service.addOrder(
                        clientId, "Проект", "OtherGame",
                        "Описание", 100, ""
                )
        );
    }

    private static void testNegativeCost() throws Exception {
        int clientId = createClient();

        expectException(
                IllegalArgumentException.class,
                () -> service.addOrder(
                        clientId, "Проект", "Terraria",
                        "Описание", -1, ""
                )
        );
    }

    private static void testUnknownClient() throws Exception {
        expectException(
                IllegalArgumentException.class,
                () -> service.addOrder(
                        9999, "Проект", "Minecraft",
                        "Описание", 100, ""
                )
        );
    }

    private static void testUnknownOrder() throws Exception {
        check(
                service.findOrder(9999) == null,
                "Несуществующий заказ должен возвращать null"
        );
    }

    private static void testValidStatus() throws Exception {
        int id = createOrder();

        service.changeStatus(id, "На анализе");

        check(
                "На анализе".equals(service.findOrder(id).getStatus()),
                "Статус не обновился"
        );
    }

    private static void testInvalidStatus() throws Exception {
        int id = createOrder();

        expectException(
                IllegalArgumentException.class,
                () -> service.changeStatus(id, "Завершён")
        );

        check(
                "Новый".equals(service.findOrder(id).getStatus()),
                "Статус изменился после запрещённого перехода"
        );
    }

    private static void testAddRequirement() throws Exception {
        int id = createOrder();

        int requirementId = service.addRequirement(
                id,
                "Добавить собственную текстуру",
                "Визуальное"
        );

        check(requirementId > 0, "Требование не получило ID");
        check(countRows("requirements", id) == 1,
                "Требование не сохранено");
    }

    private static void testAddEmployee() throws Exception {
        int id = service.addEmployee(
                new Employee(
                        "Иван Тестов",
                        "Программист",
                        "test@example.com"
                )
        );

        check(id > 0, "Сотрудник не получил ID");
        check(service.getEmployees().size() == 1,
                "Сотрудник не сохранён");
    }

    private static void testAssignment() throws Exception {
        int orderId = createOrder();

        int employeeId = service.addEmployee(
                new Employee(
                        "Иван Тестов",
                        "Программист",
                        "test@example.com"
                )
        );

        service.assignEmployee(
                orderId,
                employeeId,
                "Разработка механики"
        );

        check(countRows("assignments", orderId) == 1,
                "Назначение не сохранено");
    }

    private static void testAddTesting() throws Exception {
        int orderId = createOrder();

        service.addTesting(
                orderId,
                "Пройдено",
                "Ошибок не обнаружено"
        );

        check(countRows("testing", orderId) == 1,
                "Результат тестирования не сохранён");
    }

    private static void testAddFeedback() throws Exception {
        int orderId = createOrder();

        service.addFeedback(orderId, "Изменить текстуру");

        check(countRows("feedback", orderId) == 1,
                "Замечание не сохранено");
    }

    private static void testFeedbackChangesStatus() throws Exception {
        int id = createOrder();

        service.changeStatus(id, "На анализе");
        service.changeStatus(id, "Ожидает согласования");
        service.changeStatus(id, "Принят в работу");
        service.changeStatus(id, "В разработке");
        service.changeStatus(id, "На тестировании");
        service.changeStatus(id, "На проверке клиента");

        service.addFeedback(id, "Исправить текстуру");

        check(
                "На доработке".equals(service.findOrder(id).getStatus()),
                "Заказ не перешёл на доработку"
        );
    }

    private static void testEmptyFeedback() throws Exception {
        int id = createOrder();

        expectException(
                IllegalArgumentException.class,
                () -> service.addFeedback(id, " ")
        );
    }
}
