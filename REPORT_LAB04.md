# Звіт до лабораторної роботи № 4

## 1. Тема, номер і варіант

- Тема: потокова обробка даних у Java-проєкті (Stream API).
- Студент: ст. групи КІ-304 Кулина М.А. (акаунт GitHub: `Markian2007`); варіант 16; ОС розробки: Windows.
- Предметна область: навчальна модель «Ремонтна майстерня».
- Гілка розробки: `lab04-stream-api`.

## 2. Мета роботи

Перевести аналітику та формування звіту по замовленнях на ремонт на Java Stream API (`RepairStreamReport`), забезпечити безпечну роботу з `Optional` та захист від витоку колекцій у `Main.ProcessingResult`, налаштувати статичний аналіз SpotBugs і складання виконуваного JAR у Maven, а також покрити нову логіку модульними тестами.

## 3. Стан до і після роботи

| Ознака | До (ЛР №3) | Після (ЛР №4) |
| :---- | :---- | :---- |
| Аналітика замовлень | цикли та імперативні підрахунки | `RepairStreamReport` на базі Stream API |
| Робота з відсутнім результатом | ручні перевірки / умови | `Optional` для пошуку екстремумів і вибірок |
| Захист `ProcessingResult` | пряме повернення списку | захисне копіювання через `List.copyOf` |
| Перевірка збірки | `mvn test` (9 тестів) | `mvn clean verify package` + SpotBugs + shaded JAR |
| Тести | 9 тестів (`MainTest`, `RepairOrderTest`) | + `RepairStreamReportTest` (15 тестів) |

Попередні звіти збережено окремо у `REPORT.md` та `REPORT_LAB03.md`; цей файл (`REPORT_LAB04.md`) описує лише ЛР №4.

## 4. Реалізовані зміни та файли

- `src/main/java/ua/lpnu/kzp/RepairStreamReport.java` — запити потокової обробки даних (`Stream API`) та безпечна обробка `Optional`.
- `src/test/java/ua/lpnu/kzp/RepairStreamReportTest.java` — модульні тести JUnit 5 для запитів `RepairStreamReport` (15 тестів).
- `src/main/java/ua/lpnu/kzp/Main.java` — оновлений `record ProcessingResult` із захистом списку помилок через `List.copyOf`.
- `spotbugs-exclude.xml` — фільтр виключень для `CT_CONSTRUCTOR_THROW` у `ua.lpnu.kzp.RepairOrder`.
- `pom.xml` — конфігурація `spotbugs-maven-plugin` (`verify` / `check` із `excludeFilterFile`) та `maven-shade-plugin` (`package` / `shade` з `mainClass` `ua.lpnu.kzp.Main`).

## 5. Запити Stream API та `Optional`

У `RepairStreamReport` реалізовано потокову обробку списку `List<RepairOrder>` з використанням проміжних і термінальних операцій:

- Фільтрація замовлень за категорією/типом ремонту (`filter`, `toList`).
- Агрегація годин та виручки (`mapToDouble`, `sum`, `Collectors.summingDouble`).
- Групування замовлень за критеріями моделі (`Collectors.groupingBy`, `Collectors.counting`).
- Пошук екстремальних замовлень через `Comparator` і `max`/`min` із поверненням `Optional<RepairOrder>` без ризику `NullPointerException`.
- Формування текстового звіту з коректною обробкою порожніх вибірок (`orElse` / `ifPresentOrElse`).

## 6. Порівняння: цикли → Stream API

| Операція | Раніше (цикли / умови) | Зараз (Stream API) |
| :---- | :---- | :---- |
| Фільтрація замовлень | `for` + `if` + `add` | `stream().filter(...).toList()` |
| Сумарна вартість / години | накопичувальна змінна в циклі | `stream().mapToDouble(...).sum()` |
| Групування по категорії | ручне заповнення `Map` | `Collectors.groupingBy(...)` |
| Пошук максимуму | змінна `best = null` і перевірки | `max(Comparator...).map(...)` (`Optional`) |

## 7. Інкапсуляція та статичний аналіз (SpotBugs)

- У `Main.ProcessingResult` застосовано компактний конструктор і перевизначений аксесор `errors()` із `List.copyOf`, щоб зовнішній код не міг мутувати внутрішній стан результату.
- Для `spotbugs-maven-plugin` (4.9.7.0) підключено `${project.basedir}/spotbugs-exclude.xml` із виключенням `CT_CONSTRUCTOR_THROW` у `RepairOrder`.
- За результатами перевірки SpotBugs зафіксовано 0 помилок аналізу та 0 попереджень.

## 8. Тестування та збірка

Локальний запуск `mvn clean verify package` завершився успішно (`BUILD SUCCESS`):

- Модульні тести JUnit 5 виконано через `maven-surefire-plugin` (зокрема 15 тестів у `RepairStreamReportTest`).
- Фаза `verify` пройшла перевірку `spotbugs:4.9.7.0:check`.
- Фаза `package` сформувала виконуваний артефакт `target/lab01-1.0.0.jar` (shaded JAR із точкою входу `ua.lpnu.kzp.Main`).

## 9. Git-гілки та структура репозиторію

- Попередні етапи збережено у гілках `lab02-repair-order` та `lab03-polymorphism`.
- Лабораторну роботу №4 виконано в окремій гілці `lab04-stream-api`.
- Файли `REPORT.md` та `REPORT_LAB03.md` залишено без змін; звіт ЛР №4 винесено у `REPORT_LAB04.md`.

## 10. Академічна доброчесність

Студент (Кулина М.А., КІ-304) визначив варіант і предметну область, виконував збірку, тестування й керування гілками Git у своєму локальному середовищі. Код і структуру звіту підготовлено та перевірено з використанням AI-асистента; результати підтверджено локальним запуском `mvn clean verify package`.

## 11. Висновки

Лабораторну роботу №4 виконано в гілці `lab04-stream-api`: реалізовано потокову обробку замовлень у `RepairStreamReport` із застосуванням `Optional`, додано модульні тести `RepairStreamReportTest`, захищено `ProcessingResult` через `List.copyOf`, налаштовано `pom.xml` та `spotbugs-exclude.xml` і отримано `BUILD SUCCESS` із формуванням `target/lab01-1.0.0.jar`.