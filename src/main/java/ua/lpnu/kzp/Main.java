package ua.lpnu.kzp;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Консольна програма обробки записів ремонту (варіант 16: Ремонтна майстерня). */
public final class Main {
    private static final int EXPECTED_FIELDS = 5;
    private static final Path DEFAULT_INPUT = Path.of("data", "input.csv");
    private static final Path DEFAULT_OUTPUT = Path.of("out", "report.txt");

    private Main() {
    }

    /** Результат обробки набору рядків варіанту 16. */
    public record ProcessingResult(
            int validCount,
            double totalHours,
            double totalRevenue,
            double maxHours,
            String longestRepairLabel,
            List<String> errors
    ) {
        public ProcessingResult {
            errors = errors == null ? List.of() : List.copyOf(errors);
        }

        /** Повертає копію списку помилок. */
        public List<String> errors() {
            return List.copyOf(errors);
        }
    }

    /** Точка входу консольної програми. */
    public static void main(String[] args) {
        if (args.length == 1 && "--version".equals(args[0])) {
            System.out.printf(Locale.ROOT, "%s%n", BuildInfo.version());
            return;
        }
        if (args.length == 1 && "--help".equals(args[0])) {
            printHelp();
            return;
        }

        Path inputPath = DEFAULT_INPUT;
        Path outputPath = DEFAULT_OUTPUT;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--input" -> {
                    if (i + 1 >= args.length) {
                        System.err.printf(Locale.ROOT, "Помилка: після --input очікується шлях%n");
                        return;
                    }
                    inputPath = Path.of(args[++i]);
                }
                case "--output" -> {
                    if (i + 1 >= args.length) {
                        System.err.printf(Locale.ROOT, "Помилка: після --output очікується шлях%n");
                        return;
                    }
                    outputPath = Path.of(args[++i]);
                }
                case "--help" -> {
                    printHelp();
                    return;
                }
                default -> {
                    System.err.printf(Locale.ROOT, "Невідомий аргумент: %s%n", args[i]);
                    printHelp();
                    return;
                }
            }
        }

        try {
            List<String> lines = FileReport.readLines(inputPath);
            ProcessingResult result = processLines(lines);
            String report = formatReport(inputPath, result);
            System.out.print(report);
            FileReport.writeReport(outputPath, report);
        } catch (IOException exception) {
            System.err.printf(Locale.ROOT, "Помилка роботи з файлом: %s%n", exception.getMessage());
        }
    }

    private static void printHelp() {
        System.out.printf(
                Locale.ROOT,
                "Використання: java -jar lab01.jar [--help | --version] [--input <файл>] [--output <файл>]%n"
        );
    }

    /** Перевіряє рядки CSV і обчислює чотири показники варіанта 16. */
    public static ProcessingResult processLines(List<String> lines) {
        int validCount = 0;
        double totalHours = 0.0;
        double totalRevenue = 0.0;
        double maxHours = 0.0;
        String longestRepairLabel = "немає";
        List<String> errors = new ArrayList<>();

        for (int i = 0; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String rawLine = lines.get(i);

            if (rawLine == null || rawLine.isBlank()) {
                errors.add(String.format(Locale.ROOT, "Рядок %d: порожній рядок", lineNumber));
                continue;
            }

            String[] fields = rawLine.split(";", -1);
            if (fields.length != EXPECTED_FIELDS) {
                errors.add(String.format(
                        Locale.ROOT,
                        "Рядок %d: очікується %d полів, отримано %d",
                        lineNumber,
                        EXPECTED_FIELDS,
                        fields.length
                ));
                continue;
            }

            String client = fields[0].trim();
            String device = fields[1].trim();
            String diagnosis = fields[2].trim();

            if (client.isEmpty() || device.isEmpty() || diagnosis.isEmpty()) {
                errors.add(String.format(
                        Locale.ROOT,
                        "Рядок %d: порожнє обов'язкове текстове поле",
                        lineNumber
                ));
                continue;
            }

            double hours;
            double price;
            try {
                hours = Double.parseDouble(fields[3].trim());
                price = Double.parseDouble(fields[4].trim());
            } catch (NumberFormatException exception) {
                errors.add(String.format(
                        Locale.ROOT,
                        "Рядок %d: некоректне числове значення",
                        lineNumber
                ));
                continue;
            }

            if (!Double.isFinite(hours) || !Double.isFinite(price) || hours <= 0.0 || price < 0.0) {
                errors.add(String.format(
                        Locale.ROOT,
                        "Рядок %d: недопустиме значення годин або вартості",
                        lineNumber
                ));
                continue;
            }

            validCount++;
            totalHours += hours;
            totalRevenue += price;
            if (validCount == 1 || hours > maxHours) {
                maxHours = hours;
                longestRepairLabel = "%s — %s".formatted(client, device);
            }
        }

        if (validCount == 0) {
            errors.add("Увага: відсутні коректні записи для обчислення показників");
        }

        return new ProcessingResult(
                validCount,
                totalHours,
                totalRevenue,
                maxHours,
                longestRepairLabel,
                errors
        );
    }

    /** Формує єдиний текст звіту для консолі та файлу. */
    public static String formatReport(Path inputPath, ProcessingResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.ROOT, "=== Звіт: Ремонтна майстерня (варіант 16) ===%n"));
        sb.append(String.format(Locale.ROOT, "Джерело: %s%n", inputPath));
        sb.append(String.format(Locale.ROOT, "%-32s %12s%n", "Показник", "Значення"));
        sb.append(String.format(Locale.ROOT, "%-32s %12d%n", "Коректних записів", result.validCount()));
        sb.append(String.format(Locale.ROOT, "%-32s %12.2f%n", "Сумарний час (год)", result.totalHours()));
        sb.append(String.format(Locale.ROOT, "%-32s %12.2f%n", "Загальний виторг", result.totalRevenue()));
        sb.append(String.format(Locale.ROOT, "%-32s %12.2f%n", "Найдовший ремонт (год)", result.maxHours()));
        sb.append(String.format(Locale.ROOT, "Об'єкт найдовшого ремонту: %s%n", result.longestRepairLabel()));
        sb.append(String.format(Locale.ROOT, "Помилок розбору: %d%n", result.errors().size()));
        for (String error : result.errors()) {
            sb.append(String.format(Locale.ROOT, "  - %s%n", error));
        }
        return sb.toString();
    }
}