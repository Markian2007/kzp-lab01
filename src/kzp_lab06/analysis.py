from collections.abc import Iterable


def open_orders(orders: Iterable[dict[str, object]]) -> list[dict[str, object]]:
    """Повертає заявки зі статусом відмінним від done."""
    return [order for order in orders if str(order["status"]) != "done"]


def fault_totals(orders: Iterable[dict[str, object]]) -> dict[str, float]:
    """Рахує суму вартості ремонту за типом несправності у стабільному порядку."""
    order_list = list(orders)
    faults = {str(order["fault"]) for order in order_list}
    return {
        fault: sum(float(order["cost"]) for order in order_list if str(order["fault"]) == fault)
        for fault in sorted(faults)
    }


def devices_set(orders: Iterable[dict[str, object]]) -> set[str]:
    """Повертає множину унікальних пристроїв."""
    return {str(order["device"]) for order in orders}


def summarize_orders(
    orders: Iterable[dict[str, object]],
    *metrics: str,
    min_cost: float = 0.0,
    **labels: str,
) -> dict[str, object]:
    """Формує підсумок і довільні числові метрики для відібраних заявок."""
    filtered = [order for order in orders if float(order["cost"]) >= min_cost]
    result: dict[str, object] = {
        "count": len(filtered),
        "devices": devices_set(filtered),
        "fault_totals": fault_totals(filtered),
    }
    for metric in metrics:
        if filtered and any(metric not in order for order in filtered):
            raise ValueError(f"Невідома метрика: {metric}")
        total = sum(float(order[metric]) for order in filtered) if filtered else 0.0
        result[labels.get(metric, metric)] = total
    return result
