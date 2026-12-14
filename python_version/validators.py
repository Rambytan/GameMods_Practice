GAMES = ("Minecraft", "Terraria")
STATUSES = ("Новый", "На анализе", "Ожидает согласования", "Принят в работу",
            "В разработке", "На тестировании", "На проверке клиента",
            "На доработке", "Завершён", "Отклонён")
TRANSITIONS = {
    "Новый": ("На анализе", "Отклонён"),
    "На анализе": ("Ожидает согласования", "Отклонён"),
    "Ожидает согласования": ("Принят в работу", "Отклонён"),
    "Принят в работу": ("В разработке",),
    "В разработке": ("На тестировании",),
    "На тестировании": ("В разработке", "На проверке клиента"),
    "На проверке клиента": ("На доработке", "Завершён"),
    "На доработке": ("В разработке",),
    "Завершён": (), "Отклонён": ()
}

def nonempty(value, field):
    value = value.strip()
    if not value:
        raise ValueError(f"Поле «{field}» не должно быть пустым.")
    return value

def validate_game(game):
    game = nonempty(game, "Игра")
    if game not in GAMES:
        raise ValueError("Допустимые игры: Minecraft, Terraria.")
    return game

def validate_cost(value):
    try:
        cost = float(value.replace(",", "."))
    except (ValueError, AttributeError):
        raise ValueError("Стоимость должна быть числом.")
    if cost < 0:
        raise ValueError("Стоимость не может быть отрицательной.")
    return cost

def validate_transition(old, new):
    if new not in STATUSES or new not in TRANSITIONS.get(old, ()):
        allowed = ", ".join(TRANSITIONS.get(old, ())) or "нет"
        raise ValueError(f"Переход «{old}» → «{new}» запрещён. Допустимо: {allowed}.")
