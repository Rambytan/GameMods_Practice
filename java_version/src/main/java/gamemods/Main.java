package gamemods;

import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final OrderService SERVICE = new OrderService();

    private static String read(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine().trim();
    }

    private static int readInt(String prompt) {
        return Integer.parseInt(read(prompt));
    }

    private static double readDouble(String prompt) {
        return Double.parseDouble(read(prompt).replace(',', '.'));
    }

    private static void printMenu() {
        System.out.println("""
            ===== GAME MODS: УПРАВЛЕНИЕ ЗАКАЗАМИ =====
            1. Добавить заказчика
            2. Список заказчиков
            3. Создать заказ
            4. Список заказов
            5. Найти заказ по ID
            6. Изменить статус
            7. Добавить требование
            8. Добавить сотрудника
            9. Список сотрудников
            10. Назначить сотрудника
            11. Добавить результат тестирования
            12. Добавить замечание заказчика
            0. Выход
            =========================================
            """);
    }

    public static void main(String[] args) {
        DatabaseManager.initialize();
        boolean running = true;
        while (running) {
            printMenu();
            String choice = read("Действие: ");
            try {
                switch (choice) {
                    case "1" -> {
                        int id = SERVICE.addClient(new Client(
                            read("Имя: "), read("Email: "), read("Контакты: ")));
                        System.out.println("Заказчик добавлен. ID: " + id);
                    }
                    case "2" -> SERVICE.getClients().forEach(System.out::println);
                    case "3" -> {
                        int id = SERVICE.addOrder(readInt("ID заказчика: "),
                            read("Название: "), read("Игра (Minecraft/Terraria): "),
                            read("Описание: "), readDouble("Стоимость: "),
                            read("Срок (ГГГГ-ММ-ДД): "));
                        System.out.println("Заказ создан. ID: " + id + ", статус «Новый».");
                    }
                    case "4" -> SERVICE.getOrders().forEach(System.out::println);
                    case "5" -> {
                        ProjectOrder order = SERVICE.findOrder(readInt("ID заказа: "));
                        System.out.println(order == null ? "Заказ не найден." : order);
                        if (order != null) System.out.println("Описание: " + order.getDescription()
                            + " | Срок: " + order.getDeadline());
                    }
                    case "6" -> {
                        int id = readInt("ID заказа: ");
                        String status = read("Новый статус: ");
                        SERVICE.changeStatus(id, status);
                        System.out.println("Статус изменён.");
                    }
                    case "7" -> {
                        int id = readInt("ID заказа: ");
                        int req = SERVICE.addRequirement(id, read("Описание: "), read("Тип: "));
                        System.out.println("Требование добавлено. ID: " + req);
                    }
                    case "8" -> {
                        int id = SERVICE.addEmployee(new Employee(
                            read("Имя: "), read("Роль: "), read("Контакты: ")));
                        System.out.println("Сотрудник добавлен. ID: " + id);
                    }
                    case "9" -> SERVICE.getEmployees().forEach(System.out::println);
                    case "10" -> {
                        SERVICE.assignEmployee(readInt("ID заказа: "),
                            readInt("ID сотрудника: "), read("Задача: "));
                        System.out.println("Сотрудник назначен.");
                    }
                    case "11" -> {
                        SERVICE.addTesting(readInt("ID заказа: "),
                            read("Результат: "), read("Описание: "));
                        System.out.println("Результат тестирования сохранён.");
                    }
                    case "12" -> {
                        SERVICE.addFeedback(readInt("ID заказа: "), read("Замечание: "));
                        System.out.println("Замечание сохранено.");
                    }
                    case "0" -> running = false;
                    default -> System.out.println("Неизвестный пункт меню.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: требуется корректное число.");
            } catch (IllegalArgumentException | SQLException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Непредвиденная ошибка: " + e.getMessage());
            }
        }
        System.out.println("Работа программы завершена.");
    }
}
