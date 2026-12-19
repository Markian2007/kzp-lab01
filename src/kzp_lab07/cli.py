"""CLI для генерації звіту ремонтної майстерні на базі об'єктної моделі."""

from __future__ import annotations

import argparse
import sys
from collections.abc import Sequence

from kzp_lab07.analysis import summarize_orders
from kzp_lab07.errors import DataError
from kzp_lab07.loader import load_orders
from kzp_lab07.reporting import write_summary


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(description="Звіт ремонтної майстерні (варіант 16, ЛР №7)")
    parser.add_argument("input_csv", help="Шлях до вхідного CSV-файлу")
    parser.add_argument("output_txt", help="Шлях до вихідного текстового звіту")
    return parser


def main(argv: Sequence[str] | None = None) -> int:
    parser = build_parser()
    args = parser.parse_args(argv)
    try:
        orders = load_orders(args.input_csv)
        summary = summarize_orders(orders)
        write_summary(args.output_txt, summary)
    except DataError as exc:
        print(f"Помилка даних: {exc}", file=sys.stderr)
        return 2
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
