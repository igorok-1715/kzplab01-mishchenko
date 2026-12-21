"""Помилки читання та перевірки CSV."""


class DataError(ValueError):
    """Помилка даних із номером рядка CSV, якщо він відомий."""

    def __init__(self, message: str, line: int | None = None):
        self.line = line
        super().__init__(f"Рядок {line}: {message}" if line is not None else message)
