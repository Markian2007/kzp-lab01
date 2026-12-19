"""Завантаження та валідація заявок ремонтної майстерні з CSV."""

from __future__ import annotations

import csv
from pathlib import Path

from kzp_lab07.errors import DataError
from kzp_lab07.models import PaidRepair, RepairOrder, WarrantyRepair

EXPECTED_HEADER = ["customer", "device", "fault", "date", "cost", "status"]


def build_order_from_row(row: dict[str, str], line_number: int) -> RepairOrder:
    """Перетворює словник CSV-рядка на об'єкт відповідного підтипу."""
    raw_cost = (row.get("cost") or "").strip()
    if not raw_cost:
        raise DataError("Порожнє значення cost", line_number=line_number)
    try:
        cost = float(raw_cost)
    except ValueError as exc:
        raise DataError(f"Некоректне число cost: {raw_cost!r}", line_number=line_number) from exc

    customer = (row.get("customer") or "").strip()
    device = (row.get("device") or "").strip()
    fault = (row.get("fault") or "").strip()
    date = (row.get("date") or "").strip()
    status = (row.get("status") or "").strip()

    try:
        if status == "warranty":
            return WarrantyRepair(customer, device, fault, date, cost, status)
        return PaidRepair(customer, device, fault, date, cost, status)
    except DataError as exc:
        raise DataError(str(exc), line_number=line_number) from exc


def load_orders(csv_path: str | Path) -> list[RepairOrder]:
    """Читає CSV у UTF-8 та повертає список об'єктів RepairOrder."""
    path = Path(csv_path)
    if not path.exists():
        raise DataError(f"Файл не знайдено: {path}")

    with path.open("r", encoding="utf-8", newline="") as handle:
        reader = csv.DictReader(handle)
        if reader.fieldnames != EXPECTED_HEADER:
            raise DataError(
                f"Невірний заголовок CSV: {reader.fieldnames}; очікується {EXPECTED_HEADER}",
                line_number=1,
            )

        orders: list[RepairOrder] = []
        for line_number, row in enumerate(reader, start=2):
            if None in row or len(row) != len(EXPECTED_HEADER):
                raise DataError("Невірна кількість колонок у рядку CSV", line_number=line_number)
            orders.append(build_order_from_row(row, line_number=line_number))

    return orders
