from database import get_connection
from validators import nonempty, validate_game, validate_cost, validate_transition

def add_client(name, email, contact=""):
    with get_connection() as db:
        cur = db.execute("INSERT INTO clients(name,email,contact_info) VALUES(?,?,?)",
                         (nonempty(name,"Имя"), nonempty(email,"Email"), contact.strip()))
        return cur.lastrowid

def list_clients():
    with get_connection() as db:
        return db.execute("SELECT * FROM clients ORDER BY client_id").fetchall()

def add_order(client_id, title, game, description, cost, deadline=""):
    values = (client_id, nonempty(title,"Название"), validate_game(game),
              nonempty(description,"Описание"), validate_cost(cost), deadline.strip())
    with get_connection() as db:
        if not db.execute("SELECT 1 FROM clients WHERE client_id=?", (client_id,)).fetchone():
            raise ValueError("Заказчик не найден.")
        cur = db.execute("""INSERT INTO orders
            (client_id,title,game,description,estimated_cost,deadline)
            VALUES(?,?,?,?,?,?)""", values)
        return cur.lastrowid

def list_orders(status=None):
    sql = """SELECT o.*, c.name client_name FROM orders o
             JOIN clients c ON c.client_id=o.client_id"""
    args = ()
    if status:
        sql += " WHERE o.status=?"
        args = (status,)
    with get_connection() as db:
        return db.execute(sql + " ORDER BY o.order_id", args).fetchall()

def get_order(order_id):
    with get_connection() as db:
        return db.execute("""SELECT o.*,c.name client_name,c.email client_email
            FROM orders o JOIN clients c ON c.client_id=o.client_id
            WHERE o.order_id=?""", (order_id,)).fetchone()

def change_status(order_id, new_status):
    with get_connection() as db:
        row = db.execute("SELECT status FROM orders WHERE order_id=?", (order_id,)).fetchone()
        if row is None:
            raise ValueError("Заказ не найден.")
        validate_transition(row["status"], new_status)
        db.execute("UPDATE orders SET status=? WHERE order_id=?", (new_status, order_id))

def add_requirement(order_id, description, kind):
    with get_connection() as db:
        if not get_order(order_id):
            raise ValueError("Заказ не найден.")
        cur = db.execute("INSERT INTO requirements(order_id,description,requirement_type) VALUES(?,?,?)",
                         (order_id, nonempty(description,"Требование"), nonempty(kind,"Тип")))
        return cur.lastrowid

def add_employee(name, role, contact=""):
    with get_connection() as db:
        cur = db.execute("INSERT INTO employees(name,role,contact_info) VALUES(?,?,?)",
                         (nonempty(name,"Имя"), nonempty(role,"Роль"), contact.strip()))
        return cur.lastrowid

def list_employees():
    with get_connection() as db:
        return db.execute("SELECT * FROM employees ORDER BY employee_id").fetchall()

def assign_employee(order_id, employee_id, task):
    with get_connection() as db:
        if not get_order(order_id):
            raise ValueError("Заказ не найден.")
        if not db.execute("SELECT 1 FROM employees WHERE employee_id=?", (employee_id,)).fetchone():
            raise ValueError("Сотрудник не найден.")
        cur = db.execute("INSERT INTO assignments(order_id,employee_id,task_description) VALUES(?,?,?)",
                         (order_id, employee_id, nonempty(task,"Задача")))
        return cur.lastrowid

def add_test(order_id, result, description=""):
    with get_connection() as db:
        if not get_order(order_id):
            raise ValueError("Заказ не найден.")
        cur = db.execute("INSERT INTO testing(order_id,result,description) VALUES(?,?,?)",
                         (order_id, nonempty(result,"Результат"), description.strip()))
        return cur.lastrowid

def add_feedback(order_id, description):
    with get_connection() as db:
        row = db.execute("SELECT status FROM orders WHERE order_id=?", (order_id,)).fetchone()
        if row is None:
            raise ValueError("Заказ не найден.")
        cur = db.execute("INSERT INTO feedback(order_id,description) VALUES(?,?)",
                         (order_id, nonempty(description,"Замечание")))
        if row["status"] == "На проверке клиента":
            db.execute("UPDATE orders SET status='На доработке' WHERE order_id=?", (order_id,))
        return cur.lastrowid

def order_details(order_id):
    order = get_order(order_id)
    if order is None:
        return None
    with get_connection() as db:
        result = {"order": order}
        for key, table in (("requirements","requirements"),("assignments","assignments"),
                           ("testing","testing"),("feedback","feedback")):
            result[key] = db.execute(f"SELECT * FROM {table} WHERE order_id=?", (order_id,)).fetchall()
        return result
