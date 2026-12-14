from database import initialize_database
from orders import (add_client, list_clients, add_order, list_orders, get_order,
                    order_details, change_status, add_requirement, add_employee,
                    list_employees, assign_employee, add_test, add_feedback)
from validators import STATUSES

def number(prompt):
    return int(input(prompt).strip())

def show_orders(rows):
    if not rows:
        print("Заказов пока нет.")
    for r in rows:
        print(f"#{r['order_id']} | {r['title']} | {r['game']} | {r['client_name']} | "
              f"{r['status']} | {r['estimated_cost']:.2f}")

def show_details():
    oid = number("ID заказа: ")
    d = order_details(oid)
    if not d:
        print("Заказ не найден.")
        return
    o = d["order"]
    print(f"\n#{o['order_id']} {o['title']} | {o['game']} | {o['status']}")
    print(f"Заказчик: {o['client_name']} ({o['client_email']})")
    print(f"Описание: {o['description']}\nСтоимость: {o['estimated_cost']}\nСрок: {o['deadline']}")
    for label, key in (("Требования","requirements"),("Назначения","assignments"),
                       ("Тестирование","testing"),("Замечания","feedback")):
        print(f"\n{label}:")
        for item in d[key]:
            print(" ", dict(item))
        if not d[key]:
            print("  Нет записей.")

def menu():
    initialize_database()
    while True:
        print("""
====== GAME MODS: УПРАВЛЕНИЕ ЗАКАЗАМИ ======
1. Добавить заказчика
2. Список заказчиков
3. Создать заказ
4. Список заказов
5. Подробная информация о заказе
6. Изменить статус
7. Добавить требование
8. Добавить сотрудника
9. Список сотрудников
10. Назначить сотрудника
11. Добавить результат тестирования
12. Добавить замечание заказчика
0. Выход
===========================================
""")
        choice = input("Действие: ").strip()
        try:
            if choice == "0":
                print("До свидания.")
                break
            elif choice == "1":
                print("Добавлен заказчик ID:", add_client(
                    input("Имя: "), input("Email: "), input("Контакты: ")))
            elif choice == "2":
                rows = list_clients()
                for r in rows:
                    print(f"{r['client_id']}: {r['name']} | {r['email']} | {r['contact_info']}")
                if not rows: print("Список пуст.")
            elif choice == "3":
                oid = add_order(number("ID заказчика: "), input("Название: "),
                    input("Игра (Minecraft/Terraria): "), input("Описание: "),
                    input("Стоимость: "), input("Срок (ГГГГ-ММ-ДД): "))
                print(f"Создан заказ #{oid}, статус «Новый».")
            elif choice == "4":
                show_orders(list_orders())
            elif choice == "5":
                show_details()
            elif choice == "6":
                oid = number("ID заказа: ")
                print("Статусы:", " / ".join(STATUSES))
                change_status(oid, input("Новый статус: ").strip())
                print("Статус изменён.")
            elif choice == "7":
                print("Требование ID:", add_requirement(number("ID заказа: "),
                    input("Описание: "), input("Тип требования: ")))
            elif choice == "8":
                print("Сотрудник ID:", add_employee(input("Имя: "), input("Роль: "), input("Контакты: ")))
            elif choice == "9":
                for r in list_employees():
                    print(f"{r['employee_id']}: {r['name']} | {r['role']}")
            elif choice == "10":
                print("Назначение ID:", assign_employee(number("ID заказа: "),
                    number("ID сотрудника: "), input("Задача: ")))
            elif choice == "11":
                print("Запись тестирования ID:", add_test(number("ID заказа: "),
                    input("Результат: "), input("Описание: ")))
            elif choice == "12":
                print("Замечание ID:", add_feedback(number("ID заказа: "), input("Текст замечания: ")))
            else:
                print("Нет такого пункта.")
        except (ValueError, TypeError) as e:
            print("Ошибка:", e)
        except Exception as e:
            print("Ошибка операции:", e)

if __name__ == "__main__":
    menu()
