import argparse
import sys
from pathlib import Path

from .analysis import devices_set, fault_totals, open_orders
from .errors import DataError
from .loader import load_orders
from .reporting import format_report, write_report


def _print_data_error(error: DataError) -> None:
    try:
        sys.stderr.reconfigure(encoding="utf-8")
    except (AttributeError, ValueError):
        pass
    print(f"Помилка даних: {error}", file=sys.stderr)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Звіт ремонтної майстерні (варіант 16)")
    parser.add_argument("input_csv", type=Path)
    parser.add_argument("output_report", type=Path)
    args = parser.parse_args(argv)
    try:
        orders = load_orders(args.input_csv)
        opened = open_orders(orders)
        totals = fault_totals(opened)
        devices = devices_set(orders)
        report = format_report(orders, opened, totals, devices)
        write_report(args.output_report, report)
    except DataError as error:
        _print_data_error(error)
        return 2
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
