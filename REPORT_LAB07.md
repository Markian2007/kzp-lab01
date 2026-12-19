# Звіт до лабораторної роботи № 7

## 1. Тема, номер і варіант

- Тема: об'єктно-орієнтована обробка даних у Python (класи, @property, @dataclass, спеціальні методи, підтипи та спільний протокол).
- Студент: ст. групи КІ-304 Кулина М.А. (акаунт GitHub: `Markian2007`); варіант 16; ОС розробки: Windows; Python 3.12.
- Предметна область: навчальна модель «Ремонтна майстерня» (поля CSV: `customer, device, fault, date, cost, status`).
- Гілка розробки: `lab07-oop-models`.

## 2. Стан до і після

- До (ЛР №6): словникові записи `dict[str, object]` у `kzp_lab06`, валідація та агрегація у зовнішніх функціях.
- Після (ЛР №7): об'єкти `RepairOrder` із `@property` і setter-валідацією, підтипи `WarrantyRepair` та `PaidRepair`, протокол `CostedOrder`, незмінний `OrderSummary` (`@dataclass(frozen=True)`) та номер рядка помилки в `DataError`.

## 3. Модель, підтипи, протокол і модулі

- `src/kzp_lab07/models.py`: `CostedOrder`, `RepairOrder` (`__init__`, властивості й setter-и, `__str__`, `__repr__`, `__eq__`), `WarrantyRepair`, `PaidRepair`, `OrderSummary`.
- `src/kzp_lab07/loader.py`: перетворення CSV-рядків на об'єкти з контролем номера рядка помилки.
- `src/kzp_lab07/analysis.py`: `open_orders`, `devices_set`, `fault_totals`, `best_order`, `summarize_orders` без перевірок `isinstance` для конкретних підтипів.
- `src/kzp_lab07/reporting.py` та `src/kzp_lab07/cli.py`: детермінований запис у UTF-8 та CLI з кодом помилки `2`.
- `src/kzp_lab07/errors.py`: `DataError` з контекстом рядка.

## 4. Порівняння звітів та інфраструктура

- Контрольний звіт ЛР №6 збережено у `reports/lab06_baseline/summary.txt` для звірки формату й сумісності.
- Налаштовано `pyproject.toml` (версія `0.2.0`, точки входу `kzp-lab06-report` і `kzp-oop-report`) та workflow `.github/workflows/python-oop.yml` для `ubuntu-latest`, `windows-latest`, `macos-latest`.

## 5. Академічна доброчесність і висновки

- Ролі (менеджер, розробник, валідатор, DevOps, документатор, рецензент) застосовано ітеративно з перевіркою коду, тестів та форматування.
- Лабораторну роботу № 7 підготовлено до фінальної перевірки `pytest`, `ruff`, збірки wheel та відкриття Pull Request.
