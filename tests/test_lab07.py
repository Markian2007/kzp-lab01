from __future__ import annotations

import dataclasses
from pathlib import Path
import pytest

from kzp_lab07.analysis import best_order, open_orders, summarize_orders
from kzp_lab07.cli import main
from kzp_lab07.errors import DataError
from kzp_lab07.loader import load_orders
from kzp_lab07.models import CostedOrder, OrderSummary, PaidRepair, WarrantyRepair


def test_property_and_setter_validation() -> None:
    order = PaidRepair("Олена", "Ноутбук", "екран", "2026-11-10", 0.0, "open")
    assert order.cost == 0.0
    order.cost = 1000.0
    assert order.cost == 1000.0

    with pytest.raises(DataError):
        order.cost = -1.0
    with pytest.raises(DataError):
        order.customer = "   "


def test_subtypes_equality_and_protocol() -> None:
    warranty = WarrantyRepair("Іван", "ПК", "плата", "2026-11-11", 1000.0, "warranty")
    paid = PaidRepair("Іван", "ПК", "плата", "2026-11-11", 1000.0, "open")
    duplicate_paid = PaidRepair("Іван", "ПК", "плата", "2026-11-11", 1000.0, "open")

    assert paid == duplicate_paid
    assert warranty != paid
    assert warranty.final_cost() != paid.final_cost()
    assert isinstance(warranty, CostedOrder)
    assert isinstance(paid, CostedOrder)
    assert best_order([warranty, paid]) == paid
    assert "ПК" in str(paid)
    assert "PaidRepair" in repr(paid)


def test_summary_is_frozen_dataclass() -> None:
    summary = OrderSummary(
        total_orders=0,
        open_orders=0,
        devices=(),
        fault_totals=(),
        max_order_label="немає",
        max_order_cost=0.0,
        total_final_cost=0.0,
    )
    assert open_orders([]) == []
    assert summarize_orders([]).total_orders == 0
    with pytest.raises(dataclasses.FrozenInstanceError):
        summary.total_orders = 5  # type: ignore[misc]


def test_loader_line_number_and_cli(tmp_path: Path, capsys: pytest.CaptureFixture[str]) -> None:
    csv_path = tmp_path / "orders.csv"
    csv_path.write_text(
        "customer,device,fault,date,cost,status\n"
        'Олена,"Ноутбук, 15""",екран,2026-11-10,1850.0,open\n'
        "Іван,Телефон,батарея,2026-11-11,500.0,warranty\n"
        'Олена,"Ноутбук, 15""",екран,2026-11-10,1850.0,open\n',
        encoding="utf-8",
    )
    orders = load_orders(csv_path)
    assert len(orders) == 3
    assert isinstance(orders[0], PaidRepair)
    assert isinstance(orders[1], WarrantyRepair)

    out_file = tmp_path / "out" / "summary.txt"
    assert main([str(csv_path), str(out_file)]) == 0
    assert out_file.exists()

    bad_csv = tmp_path / "bad.csv"
    bad_csv.write_text(
        "customer,device,fault,date,cost,status\nОлена,ПК,екран,2026-11-10,bad,open\n",
        encoding="utf-8",
    )
    rc = main([str(bad_csv), str(tmp_path / "fail.txt")])
    assert rc == 2
    err = capsys.readouterr().err
    assert "Рядок 2:" in err
