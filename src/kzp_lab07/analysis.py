"""Аналітика над об'єктами замовлень через спільний протокол CostedOrder."""

from __future__ import annotations

from collections.abc import Sequence

from kzp_lab07.models import CostedOrder, OrderSummary


def open_orders(orders: Sequence[CostedOrder]) -> list[CostedOrder]:
    """Повертає відкриті заявки (status != 'done')."""
    return [order for order in orders if order.status != "done"]


def devices_set(orders: Sequence[CostedOrder]) -> set[str]:
    """Повертає множину пристроїв."""
    return {order.device for order in orders}


def fault_totals(orders: Sequence[CostedOrder]) -> dict[str, float]:
    """Підраховує суми фінальної вартості за видами несправностей."""
    totals: dict[str, float] = {}
    for order in orders:
        totals[order.fault] = round(totals.get(order.fault, 0.0) + order.final_cost(), 2)
    return dict(sorted(totals.items()))


def best_order(orders: Sequence[CostedOrder]) -> CostedOrder | None:
    """Повертає заявку з найбільшою фінальною вартістю або None для порожнього входу."""
    return max(orders, key=lambda item: item.final_cost(), default=None)


def summarize_orders(orders: Sequence[CostedOrder]) -> OrderSummary:
    """Формує незмінний підсумок OrderSummary."""
    opened = open_orders(orders)
    devices = tuple(sorted(devices_set(orders)))
    fault_items = tuple(fault_totals(orders).items())
    total_final = round(sum(order.final_cost() for order in orders), 2)
    top = best_order(orders)

    if top is None:
        max_label = "немає"
        max_cost = 0.0
    else:
        max_label = f"{top.device} ({top.customer})"
        max_cost = top.final_cost()

    return OrderSummary(
        total_orders=len(orders),
        open_orders=len(opened),
        devices=devices,
        fault_totals=fault_items,
        max_order_label=max_label,
        max_order_cost=max_cost,
        total_final_cost=total_final,
    )
