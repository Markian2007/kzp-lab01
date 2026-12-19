from pathlib import Path


def format_report(
    all_orders: list[dict[str, object]],
    opened: list[dict[str, object]],
    totals_by_fault: dict[str, float],
    devices: set[str],
) -> str:
    """Формує детермінований текстовий звіт для варіанта 16."""
    most_expensive = max(opened, key=lambda item: float(item["cost"])) if opened else None
    lines = [
        f"Всього заявок: {len(all_orders)}",
        f"Відкриті заявки: {len(opened)}",
        "Пристрої: " + (", ".join(sorted(devices)) if devices else "немає"),
        "Суми за несправностями:",
    ]
    for fault, amount in sorted(totals_by_fault.items()):
        lines.append(f"  {fault}: {amount:.2f}")
    if most_expensive is not None:
        lines.append(
            f"Найдорожчий ремонт: {most_expensive['device']} "
            f"({most_expensive['customer']}) - {float(most_expensive['cost']):.2f}"
        )
    else:
        lines.append("Найдорожчий ремонт: немає")
    return "\n".join(lines) + "\n"


def write_report(path: Path, text: str) -> None:
    """Створює каталог і записує звіт у UTF-8 через with."""
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8", newline="\n") as target:
        target.write(text)
