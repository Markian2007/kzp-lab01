# Звіт до лабораторної роботи №3

**Тема:** Розгортання Java-проєкту та базова обробка даних  
**Студент:** ст. групи КІ-304 Кулина М.А. (GitHub: `Markian2007`)  
**Предметна область:** навчальна модель «Ремонтна майстерня»  
**Номер варіанта:** 16  
**Операційна система:** Windows  
**Гілка:** `lab03-polymorphism`

## Реалізовані компоненти
- Поліморфна ієрархія `RepairOrder` (`PaidRepair`, `WarrantyRepair`, `RepairKind`)
- Обробка CSV-рядків і валідація у `Main.processLines` та формування звіту у `Main.formatReport`
- Модульні тести: `RepairOrderTest` (5/5) та `MainTest` (4/4)

## Перевірка
- Команда: `mvn test`
- Результат: `Tests run: 9, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`)
