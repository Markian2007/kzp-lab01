"""Моделі предметної області «Ремонтна майстерня» (варіант 16)."""

from __future__ import annotations

from dataclasses import dataclass
from kzp_lab07.errors import DataError
from typing import Protocol, runtime_checkable


@runtime_checkable
class CostedOrder(Protocol):
    """Спільний протокол об'єктів замовлення з розрахунком фінальної вартості."""

    @property
    def customer(self) -> str:
        """Ім'я клієнта."""

    @property
    def device(self) -> str:
        """Назва пристрою."""

    @property
    def fault(self) -> str:
        """Тип несправності."""

    @property
    def status(self) -> str:
        """Поточний статус заявки."""

    def final_cost(self) -> float:
        """Повертає фінальну вартість обслуговування."""


@dataclass(frozen=True)
class OrderSummary:
    """Незмінний підсумок обробки заявок ремонтної майстерні."""

    total_orders: int
    open_orders: int
    devices: tuple[str, ...]
    fault_totals: tuple[tuple[str, float], ...]
    max_order_label: str
    max_order_cost: float
    total_final_cost: float


class RepairOrder:
    """Базова сутність заявки ремонтної майстерні з інкапсульованим станом."""

    def __init__(
        self,
        customer: str,
        device: str,
        fault: str,
        date: str,
        cost: float,
        status: str,
    ) -> None:
        self._customer = ""
        self._device = ""
        self._fault = ""
        self._date = ""
        self._cost = 0.0
        self._status = ""

        self.customer = customer
        self.device = device
        self.fault = fault
        self.date = date
        self.cost = cost
        self.status = status

    @property
    def customer(self) -> str:
        return self._customer

    @customer.setter
    def customer(self, value: str) -> None:
        cleaned = value.strip()
        if not cleaned:
            raise DataError("Поле customer не може бути порожнім")
        self._customer = cleaned

    @property
    def device(self) -> str:
        return self._device

    @device.setter
    def device(self, value: str) -> None:
        cleaned = value.strip()
        if not cleaned:
            raise DataError("Поле device не може бути порожнім")
        self._device = cleaned

    @property
    def fault(self) -> str:
        return self._fault

    @fault.setter
    def fault(self, value: str) -> None:
        cleaned = value.strip()
        if not cleaned:
            raise DataError("Поле fault не може бути порожнім")
        self._fault = cleaned

    @property
    def date(self) -> str:
        return self._date

    @date.setter
    def date(self, value: str) -> None:
        cleaned = value.strip()
        if not cleaned:
            raise DataError("Поле date не може бути порожнім")
        self._date = cleaned

    @property
    def cost(self) -> float:
        return self._cost

    @cost.setter
    def cost(self, value: float) -> None:
        if isinstance(value, bool) or not isinstance(value, int | float):
            raise DataError("Поле cost має бути числом")
        numeric = float(value)
        if numeric < 0.0:
            raise DataError("Поле cost не може бути від'ємним")
        self._cost = numeric

    @property
    def status(self) -> str:
        return self._status

    @status.setter
    def status(self, value: str) -> None:
        cleaned = value.strip()
        if not cleaned:
            raise DataError("Поле status не може бути порожнім")
        self._status = cleaned

    def is_open(self) -> bool:
        """Повертає True, якщо заявка ще не завершена."""
        return self._status != "done"

    def final_cost(self) -> float:
        """Базова формула розрахунку вартості (перевизначається у підтипах)."""
        return self._cost

    def __str__(self) -> str:
        return f"{self._device} ({self._customer}) - {self.final_cost():.2f}"

    def __repr__(self) -> str:
        return (
            f"{type(self).__name__}(customer={self._customer!r}, device={self._device!r}, "
            f"fault={self._fault!r}, date={self._date!r}, cost={self._cost!r}, "
            f"status={self._status!r})"
        )

    def __eq__(self, other: object) -> bool:
        if not isinstance(other, RepairOrder):
            return NotImplemented
        return type(self) is type(other) and (
            self._customer,
            self._device,
            self._fault,
            self._date,
            self._cost,
            self._status,
        ) == (
            other._customer,
            other._device,
            other._fault,
            other._date,
            other._cost,
            other._status,
        )


class WarrantyRepair(RepairOrder):
    """Гарантійний ремонт: покриває 90% базової вартості (клієнт сплачує 10%)."""

    def final_cost(self) -> float:
        return round(self.cost * 0.10, 2)


class PaidRepair(RepairOrder):
    """Платний ремонт: застосовує 5% знижку постійного сервісу."""

    def final_cost(self) -> float:
        return round(self.cost * 0.95, 2)
