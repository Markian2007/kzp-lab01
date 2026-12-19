# Звіт до лабораторної роботи № 7

## 1. Тема, номер і варіант

- Тема: об'єктно-орієнтована обробка даних у Python (класи, `@property`, `@dataclass`, спеціальні методи, підтипи та спільний протокол).
- Студент: ст. групи КІ-304 Кулина М.А. (акаунт GitHub: `Markian2007`); варіант 16; ОС розробки: Windows.
- Предметна область: навчальна модель «Ремонтна майстерня» (поля CSV: `customer, device, fault, date, cost, status`).
- Гілка розробки: `lab07-oop-models` (коміт `feat(lab07): implement OOP repair models, tests, CI, and report`).

## 2. Мета роботи

Перетворити словникові записи попередньої Python-роботи на об'єктно-орієнтовану модель у пакеті `kzp_lab07`: реалізувати базову сутність `RepairOrder` з інкапсульованим станом і setter-валідацією, два підтипи (`WarrantyRepair`, `PaidRepair`) із різними формулами `final_cost()`, спільний протокол `CostedOrder`, незмінний підсумок `OrderSummary` (`@dataclass(frozen=True)`), розширений `loader.py` з контекстом номера рядка помилки, покрити контракт модульними й CLI-тестами `pytest`, пройти перевірки `ruff`, зібрати wheel та налаштувати GitHub Actions.

## 3. Стан до і після роботи

| Ознака | До (ЛР №6) | Після (ЛР №7) |
| :---- | :---- | :---- |
| Модель запису | словники `dict[str, object]` у `kzp_lab06` | класи `RepairOrder`, `WarrantyRepair`, `PaidRepair` у `src/kzp_lab07/models.py` |
| Валідація та інваріанти | функції в `loader.py` | `@property` та setter-валідація в `RepairOrder` + номер рядка помилки в `DataError` |
| Агрегація та поліморфізм | одна функція для всіх словників | спільний протокол `CostedOrder` та `final_cost()` без перевірок `isinstance` в `analysis.py` |
| Підсумок аналізу | кортеж / словник результату | незмінний `@dataclass(frozen=True) class OrderSummary` |
| Перевірка якості | `pytest -v` (`6 passed`) + `ruff check` | `pytest -v` (`10 passed`), `ruff check` (`All checks passed!`), `ruff format --check` (`21 files already formatted`) |
| Артефакти збірки | `dist/kzp_lab06_repair-0.1.0-py3-none-any.whl` | `dist/kzp_oop_report-0.2.0-py3-none-any.whl` + CI-матриця GitHub Actions |

Попередні звіти збережено окремо у `REPORT.md`, `REPORT_LAB03.md`, `REPORT_LAB04.md`, `REPORT_LAB05.md` та `REPORT_LAB06.md`; цей файл (`REPORT_LAB07.md`) описує лише ЛР №7.

## 4. Реалізовані зміни та файли

- `pyproject.toml` — оновлена конфігурація пакета `kzp-oop-report` (`0.2.0`), точки входу `kzp-lab06-report` та `kzp-oop-report`, налаштування `pytest`, `ruff` (`line-length = 100`, `quote-style = "double"`, `line-ending = "lf"`).
- `.github/workflows/python-oop.yml` — workflow CI для запуску `pytest`, `ruff check`, `ruff format --check` і збірки wheel на `ubuntu-latest`, `windows-latest` та `macos-latest`.
- `src/kzp_lab07/__init__.py` — публічний API пакета (`CostedOrder`, `DataError`, `OrderSummary`, `PaidRepair`, `RepairOrder`, `WarrantyRepair`).
- `src/kzp_lab07/errors.py` — кастомний виняток `DataError` з підтримкою `line_number` для точного контексту помилки у CSV.
- `src/kzp_lab07/models.py` — протокол `CostedOrder`, базовий клас `RepairOrder` (`@property`, setter-и, `__str__`, `__repr__`, `__eq__`), підтипи `WarrantyRepair` і `PaidRepair`, незмінний `OrderSummary` (`@dataclass(frozen=True)`).
- `src/kzp_lab07/loader.py` — перетворення CSV-рядків на об'єкти відповідного підтипу з перевіркою заголовка, кількості колонок та номера рядка при помилці.
- `src/kzp_lab07/analysis.py` — функції `open_orders`, `devices_set`, `fault_totals`, `best_order` і `summarize_orders`, що працюють через протокол `CostedOrder` без `isinstance`.
- `src/kzp_lab07/reporting.py` — детерміноване форматування звіту та запис у файл у кодуванні UTF-8 без BOM.
- `src/kzp_lab07/cli.py` — CLI-інтерфейс (`argparse`) із кодом завершення `0` при успіху та `2` при `DataError`.
- `tests/test_lab07.py` — поведінкові тести властивостей і setter-ів, рівності, підтипів, протоколу, `FrozenInstanceError`, порожнього входу, номера рядка помилки та CLI.
- `reports/lab06_baseline/summary.txt` — контрольна копія звіту ЛР №6 для перевірки сумісності.
- `reports/summary_lab07.txt` — згенерований підсумковий звіт об'єктної моделі за варіантом 16.

## 5. Модель даних, підтипи, протокол і обробка помилок

- `RepairOrder` інкапсулює поля `customer`, `device`, `fault`, `date`, `cost`, `status`, перевіряє непустоту текстових атрибутів, числовий тип та невід'ємність `cost` у setter-ах, і реалізує `__str__`, `__repr__` та `__eq__` (з перевіркою `type(self) is type(other)`).
- Підтипи поліморфно перевизначають `final_cost()`:
  - `WarrantyRepair` — гарантійний ремонт (клієнт сплачує 10% базової вартості).
  - `PaidRepair` — платний ремонт (знижка 5%, клієнт сплачує 95% базової вартості).
- `CostedOrder` (`@runtime_checkable class CostedOrder(Protocol)`) описує контракт для функцій в `analysis.py`, тому додавання нового підтипу не вимагає змін у логіці агрегації.
- `DataError` зберігає `line_number` і формує повідомлення виду `Рядок N: ...`, не маскуючи першопричину помилки.

## 6. Порівняння звітів та кодування

| Аспект | Реалізація |
| :---- | :---- |
| Кодування вихідних файлів | UTF-8 без BOM (`\n`) для коректної роботи `tomllib`, `csv` та кирилиці |
| Базовий звіт ЛР №6 (`reports/lab06_baseline/summary.txt`) | 6 заявок, 4 відкриті; `батарея: 0.00`, `екран: 2950.00`, `роз'єм: 640.00`; найдорожчий ремонт — `Ноутбук, 15"` (Олена Коваль) - `1850.00` |
| Новий звіт ЛР №7 (`reports/summary_lab07.txt`) | 6 заявок, 4 відкриті; `батарея: 0.00`, `екран: 2802.50`, `живлення: 874.47`, `роз'єм: 608.00`, `ролик: 427.50`; найдорожчий ремонт — `Ноутбук, 15"` (Олена Коваль) - `1757.50` |
| Сумісність формату | збережено структуру, порядок секцій, кодування UTF-8 та детерміноване сортування пристроїв і несправностей |

## 7. Тестування, лінтинг і збірка

- Під час інтеграції усунуто `NameError: name 'DataError' is not defined` у `src/kzp_lab07/models.py` (додано імпорт `DataError` з `kzp_lab07.errors`), виправлено невикористаний імпорт `RepairOrder` і форматування рядка у `tests/test_lab07.py`.
- Перевірка лінтером: `.venv\Scripts\ruff.exe check` -> `All checks passed!`.
- Перевірка форматування: `.venv\Scripts\ruff.exe format --check` -> `21 files already formatted`.
- Модульні та CLI-тести: `.venv\Scripts\python.exe -m pytest -v` -> `10 passed in 0.09s` (6 тестів `test_lab06.py` + 4 тести `test_lab07.py`).
- Збірка пакета: `.venv\Scripts\python.exe -m build --wheel` -> успішно зібрано `dist/kzp_oop_report-0.2.0-py3-none-any.whl` (містить обидва пакети `kzp_lab06` і `kzp_lab07`).

## 8. Git-гілки та структура репозиторію

- Роботу над ЛР №7 виконано в окремій гілці `lab07-oop-models` та відправлено на `origin/lab07-oop-models` (`Everything up-to-date`, `nothing to commit, working tree clean`).
- Попередні звіти (`REPORT.md`, `REPORT_LAB03.md`, `REPORT_LAB04.md`, `REPORT_LAB05.md`, `REPORT_LAB06.md`) залишено без змін; звіт ЛР №7 винесено у `REPORT_LAB07.md`.
- Каталоги `.venv/`, `build/`, `dist/`, `*.egg-info/`, `__pycache__/`, `.pytest_cache/`, `.ruff_cache/` виключені через `.gitignore`.

## 9. Академічна доброчесність

Студент (Кулина М.А., КІ-304) визначив варіант 16 і предметну область, виконував локальні перевірки, виправлення, тестування, збірку wheel та керування гілками Git. Структура пакетів, шаблон workflow, виправлення помилки імпорту та оформлення звіту перевірялися за участі AI-асистента; усі результати підтверджено локальними запусками `ruff`, `pytest`, `build` та Git.

## 10. Висновки

Лабораторну роботу №7 виконано у гілці `lab07-oop-models`: словникові записи попередньої роботи переведено на об'єктно-орієнтовану модель у пакеті `kzp_lab07` (`RepairOrder`, `WarrantyRepair`, `PaidRepair`, `CostedOrder`, `OrderSummary`), збережено сумісність із форматом звіту та тестами ЛР №6 (`10 passed`), пройдено `ruff check` і `ruff format --check`, налаштовано CI workflow та зібрано wheel `dist/kzp_oop_report-0.2.0-py3-none-any.whl`.
