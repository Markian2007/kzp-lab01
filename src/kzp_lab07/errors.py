"""Винятки пакета kzp_lab07."""


class DataError(ValueError):
    """Помилка формату, структури або валідації вхідних даних."""

    def __init__(self, message: str, line_number: int | None = None) -> None:
        self.line_number = line_number
        full_message = f"Рядок {line_number}: {message}" if line_number is not None else message
        super().__init__(full_message)
