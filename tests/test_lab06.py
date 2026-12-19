from pathlib import Path
import pytest

from kzp_lab06.analysis import devices_set, fault_totals, open_orders, summarize_orders
from kzp_lab06.cli import main
from kzp_lab06.errors import DataError
from kzp_lab06.loader import load_orders


def test_load_orders_valid_csv(tmp_path: Path) -> None:
    csv_path = tmp_path / "orders.csv"
    csv_path.write_text(
        "customer,device,fault,date,cost,status\n"
        'Олена,"Ноутбук, 15""",екран,2026-11-10,1850.0,open\n'
        "Іван,Телефон,батарея,2026-11-11,0.0,done\n",
        encoding="utf-8",
    )
    orders = load_orders(csv_path)
    assert len(orders) == 2
    assert orders[0]["cost"] == 1850.0
    assert orders[1]["status"] == "done"


@pytest.mark.parametrize(
    "content",
    [
        "wrong,header\na,b\n",
        "customer,device,fault,date,cost,status\nОлена,Ноутбук,екран,2026-11-10,abc,open\n",
        "customer,device,fault,date,cost,status\nОлена,Ноутбук,екран,2026-11-10,-5.0,open\n",
    ],
)
def test_load_orders_invalid_raises_data_error(tmp_path: Path, content: str) -> None:
    csv_path = tmp_path / "bad.csv"
    csv_path.write_text(content, encoding="utf-8")
    with pytest.raises(DataError):
        load_orders(csv_path)


def test_analysis_and_summarize() -> None:
    orders = [
        {
            "customer": "A",
            "device": "ПК",
            "fault": "екран",
            "date": "2026-11-10",
            "cost": 100.0,
            "status": "open",
        },
        {
            "customer": "B",
            "device": "ПК",
            "fault": "екран",
            "date": "2026-11-11",
            "cost": 200.0,
            "status": "done",
        },
        {
            "customer": "C",
            "device": "Телефон",
            "fault": "батарея",
            "date": "2026-11-12",
            "cost": 50.0,
            "status": "in_progress",
        },
    ]
    opened = open_orders(orders)
    assert len(opened) == 2
    assert devices_set(orders) == {"ПК", "Телефон"}
    assert fault_totals(opened) == {"батарея": 50.0, "екран": 100.0}
    summary = summarize_orders(opened, "cost", min_cost=60.0, cost="total_cost")
    assert summary["count"] == 1
    assert summary["total_cost"] == 100.0


def test_cli_success_and_error(tmp_path: Path, capsys: pytest.CaptureFixture[str]) -> None:
    out_file = tmp_path / "out" / "report.txt"
    rc = main(["data/input.csv", str(out_file)])
    assert rc == 0
    assert out_file.exists()

    bad_csv = tmp_path / "bad.csv"
    bad_csv.write_text("bad\n1\n", encoding="utf-8")
    rc_err = main([str(bad_csv), str(tmp_path / "fail.txt")])
    assert rc_err == 2
    captured = capsys.readouterr()
    assert "Помилка даних:" in captured.err
