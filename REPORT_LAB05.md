# Звіт до лабораторної роботи № 5

## 1. Тема, номер і варіант

- Тема: параметризоване сховище, винятки й CSV-експорт у Java-проєкті.
- Студент: ст. групи КІ-304 Кулина М.А. (акаунт GitHub: `Markian2007`); варіант 16; ОС розробки: Windows.
- Предметна область: навчальна модель «Ремонтна майстерня».
- Гілка розробки: `lab05-csv-export`.

## 2. Мета роботи

Замінити пряме зберігання в пам'яті на узагальнене сховище `Repository<T>`, реалізувати власний checked-виняток `DataStorageException` зі збереженням першопричини (`cause`), додати анотацію `@CsvColumn` та рефлексивний експортер `CsvExporter`, забезпечити коректний розбір CSV у `CsvParser` (включно з екранованими значеннями й багаторядковими полями) і перевірити round-trip у кодуванні UTF-8 із покриттям змінами модульними тестами.

## 3. Стан до і після роботи

| Ознака | До (ЛР №4) | Після (ЛР №5) |
| :---- | :---- | :---- |
| Сховище записів | списки та потокова аналітика в пам'яті | параметризоване `Repository<T>` (`add`, `all`, `find`) |
| Обробка помилок збереження | локальні/загальні перевірки | `DataStorageException` із ланцюжком `cause` |
| Опис колонок і серіалізація | відсутній механізм CSV-експорту | `@CsvColumn`, `CsvExporter`, `CsvParser`, `RepairOrderRecord` |
| Перевірка збірки | `mvn clean verify package` + SpotBugs + shaded JAR | `mvn -o clean test verify package` + відновлення UTF-8 без BOM |
| Тести | `MainTest`, `RepairOrderTest`, `RepairStreamReportTest` | + `StorageTest` (знімок, предикат, escaping, round-trip, `cause`) |

Попередні звіти збережено окремо у `REPORT.md`, `REPORT_LAB03.md` та `REPORT_LAB04.md`; цей файл (`REPORT_LAB05.md`) описує лише ЛР №5.

## 4. Реалізовані зміни та файли

- `src/main/java/ua/lpnu/kzp/Repository.java` — узагальнене сховище без raw types із поверненням незмінного знімка (`List.copyOf`) та пошуком за `Predicate<? super T>`.
- `src/main/java/ua/lpnu/kzp/DataStorageException.java` — checked-виняток для помилок читання, запису, рефлексії й розбору зі збереженням `cause`.
- `src/main/java/ua/lpnu/kzp/CsvColumn.java` — анотація колонок CSV (`@Retention(RetentionPolicy.RUNTIME)`, `@Target(ElementType.FIELD)`).
- `src/main/java/ua/lpnu/kzp/CsvExporter.java` — рефлексивний експортер у UTF-8 із детермінованим порядком полів та екрануванням CSV.
- `src/main/java/ua/lpnu/kzp/CsvParser.java` — сканер станів для розбору документів CSV (`parseDocument` / `parse`) з підтримкою лапок і переносів рядків.
- `src/main/java/ua/lpnu/kzp/RepairOrderRecord.java` — модель запису замовлення варіанта 16 (ключ round-trip `customer + date`, валідація, `fromCsv`/`fromFields`, `equals`/`hashCode`, відновлення кодування UTF-8 без BOM).
- `src/test/java/ua/lpnu/kzp/StorageTest.java` — модульні тести JUnit 5 для `Repository<T>`, CSV round-trip, екранування та ланцюжка винятків.

## 5. Сховище, модель даних і винятки

- `Repository<T>` ізолює колекцію записів, повертає незмінний знімок через `all()` і виконує фільтрацію за `Predicate<? super T>`.
- `RepairOrderRecord` перевіряє обов'язкові поля, дату, вид ремонту та невід'ємну вартість у конструкторі, підтримує узгоджені `equals`/`hashCode` і відновлення з розібраних полів (`fromFields`) або рядка (`fromCsv`).
- `DataStorageException` зберігає першопричину (`IOException`, помилки доступу рефлексії або помилки парсингу) у `getCause()`.

## 6. CSV-експорт, парсинг і round-trip

| Аспект | Реалізація |
| :---- | :---- |
| Анотація полів | `@CsvColumn` рівня `RUNTIME` на полях `RepairOrderRecord` |
| Порядок колонок | детерміноване впорядкування анотованих полів |
| Escaping у CSV | подвійні лапки для значень із комами, лапками або `\r`/`\n` |
| Кодування файлу | явне `StandardCharsets.UTF_8` (без BOM у вихідних файлах) |
| Round-trip перевірка | запис -> `CsvParser.parseDocument` -> `fromFields` -> порівняння через `equals` |

## 7. Тестування та збірка

- Під час інтеграції усунуто проблеми кодування / UTF-8 BOM у `RepairOrderRecord.java` та перевірено компіляцію `StorageTest.java`.
- Локальна перевірка виконувалась через `mvn -o clean test verify package` (`BUILD SUCCESS`) із формуванням shaded JAR `target/lab01-1.0.0.jar`.
- Для запуску JAR у консолі Windows без викривлення кирилиці використовується UTF-8.

## 8. Git-гілки та структура репозиторію

- Роботу над ЛР №5 виконано в гілці `lab05-csv-export`.
- Файли `REPORT.md`, `REPORT_LAB03.md` та `REPORT_LAB04.md` залишено без змін; звіт ЛР №5 винесено у `REPORT_LAB05.md`.
- До коміту та push готуються зміни `src/main/java/ua/lpnu/kzp/RepairOrderRecord.java` і `REPORT_LAB05.md`.

## 9. Академічна доброчесність

Студент (Кулина М.А., КІ-304) визначив варіант і предметну область, виконував збірку, тестування й керування гілками Git у своєму локальному середовищі. Код, виправлення кодування та структуру звіту перевірено з використанням AI-асистента; фінальні рішення підтверджено локальним запуском Maven і тестів.

## 10. Висновки

Лабораторну роботу №5 виконано в гілці `lab05-csv-export`: реалізовано узагальнене сховище `Repository<T>`, виняток `DataStorageException` із `cause`, анотацію `@CsvColumn`, експортер `CsvExporter`, парсер `CsvParser`, модель `RepairOrderRecord` і тести `StorageTest`, зберігши попередні звіти незмінними та отримавши успішну збірку `target/lab01-1.0.0.jar`.