"""Форматування та запис звіту ремонтної майстерні."""

from __future__ import annotations

from pathlib import Path

from kzp_lab07.models import OrderSummary


def format_summary(summary: OrderSummary) -> str:
    """Формує детермінований текстовий звіт."""
    devices_text = ", ".join(summary.devices) if summary.devices else "немає"
    lines = [
        f"Всього заявок: {summary.total_orders}",
        f"Відкриті заявки: {summary.open_orders}",
        f"Пристрої: {devices_text}",
        "Суми за несправностями:",
    ]
    if summary.fault_totals:
        for fault, amount in summary.fault_totals:
            lines.append(f"  {fault}: {amount:.2f}")
    else:
        lines.append("  немає")
    lines.append(f"Найдорожчий ремонт: {summary.max_order_label} - {summary.max_order_cost:.2f}")
    return "\n".join(lines) + "\n"


def write_summary(output_path: str | Path, summary: OrderSummary) -> Path:
    """Записує звіт у файл у кодуванні UTF-8 без BOM."""
    path = Path(output_path)
    path.parent.mkdir(parents=True, exist_ok=True)
    content = format_summary(summary)
    with path.open("w", encoding="utf-8", newline="\n") as handle:
        handle.write(content)
    return path
