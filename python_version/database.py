import sqlite3
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DB_PATH = ROOT / "database" / "game_mods.db"

def get_connection():
    DB_PATH.parent.mkdir(parents=True, exist_ok=True)
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    conn.execute("PRAGMA foreign_keys = ON")
    return conn

def initialize_database():
    with get_connection() as db:
        db.executescript("""
        CREATE TABLE IF NOT EXISTS clients(
            client_id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL, email TEXT NOT NULL, contact_info TEXT DEFAULT '');
        CREATE TABLE IF NOT EXISTS orders(
            order_id INTEGER PRIMARY KEY AUTOINCREMENT,
            client_id INTEGER NOT NULL, title TEXT NOT NULL,
            game TEXT NOT NULL CHECK(game IN ('Minecraft','Terraria')),
            description TEXT NOT NULL, estimated_cost REAL NOT NULL CHECK(estimated_cost>=0),
            deadline TEXT DEFAULT '', status TEXT NOT NULL DEFAULT 'Новый',
            created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
            FOREIGN KEY(client_id) REFERENCES clients(client_id));
        CREATE TABLE IF NOT EXISTS requirements(
            requirement_id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL,
            description TEXT NOT NULL, requirement_type TEXT NOT NULL,
            FOREIGN KEY(order_id) REFERENCES orders(order_id) ON DELETE CASCADE);
        CREATE TABLE IF NOT EXISTS employees(
            employee_id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL, role TEXT NOT NULL, contact_info TEXT DEFAULT '');
        CREATE TABLE IF NOT EXISTS assignments(
            assignment_id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL,
            employee_id INTEGER NOT NULL, task_description TEXT NOT NULL,
            FOREIGN KEY(order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
            FOREIGN KEY(employee_id) REFERENCES employees(employee_id));
        CREATE TABLE IF NOT EXISTS testing(
            testing_id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL,
            test_date TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, result TEXT NOT NULL,
            description TEXT DEFAULT '',
            FOREIGN KEY(order_id) REFERENCES orders(order_id) ON DELETE CASCADE);
        CREATE TABLE IF NOT EXISTS feedback(
            feedback_id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL,
            description TEXT NOT NULL, created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
            status TEXT NOT NULL DEFAULT 'Новое',
            FOREIGN KEY(order_id) REFERENCES orders(order_id) ON DELETE CASCADE);
        CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status);
        CREATE INDEX IF NOT EXISTS idx_orders_client ON orders(client_id);
        """)
