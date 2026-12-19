import csv
from pathlib import Path

from .errors import DataError

REQUIRED_FIELDS = {"customer", "device", "fault", "date", "cost", "status"}


def load_orders(path: Path) -> list[dict[str, object]]:
    """Читає CSV у UTF-8, перевіряє заголовок і перетворює cost у float."""
    try:
        with path.open("r", encoding="utf-8", newline="") as source:
            reader = csv.DictReader(source)
            if reader.fieldnames is None or set(reader.fieldnames) != REQUIRED_FIELDS:
                raise DataError("Рядок 1: некоректний заголовок CSV")

            orders: list[dict[str, object]] = []
            for row_number, row in enumerate(reader, start=2):
                if None in row or any(value is None for value in row.values()):
                    raise DataError(f"Рядок {row_number}: відсутнє або зайве поле")
                customer = row["customer"].strip()
                device = row["device"].strip()
                fault = row["fault"].strip()
                date = row["date"].strip()
                status = row["status"].strip()
                if not customer or not device or not fault or not date or not status:
                    raise DataError(f"Рядок {row_number}: порожнє обов'язкове текстове поле")
                try:
                    cost = float(row["cost"])
                except (TypeError, ValueError) as error:
                    raise DataError(f"Рядок {row_number}: поле cost має бути числом") from error
                if cost < 0:
                    raise DataError(f"Рядок {row_number}: поле cost не може бути від'ємним")
                orders.append(
                    {
                        "customer": customer,
                        "device": device,
                        "fault": fault,
                        "date": date,
                        "cost": cost,
                        "status": status,
                    }
                )
            return orders
    except OSError as error:
        raise DataError(f"Не вдалося прочитати файл: {path}") from error
