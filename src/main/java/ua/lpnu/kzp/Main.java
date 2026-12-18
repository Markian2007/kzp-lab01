package ua.lpnu.kzp;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Main {
    private static final Path DEFAULT_INPUT = Path.of("data", "input.csv");

    private Main() {
    }

    public record ProcessingResult(
            int validCount,
            double totalHours,
            double totalRevenue,
            double maxHours,
            String longestRepairLabel,
            List<String> errors) {
        public ProcessingResult {
            errors = errors == null ? List.of() : List.copyOf(errors);
        }

        @Override
        public List<String> errors() {
            return List.copyOf(errors);
        }
    }

    public static void main(String[] args) {
        Path inputPath = args.length > 0 ? Path.of(args[0]) : DEFAULT_INPUT;
        ProcessingResult result = processLines(readLines(inputPath));
        System.out.print(formatReport(inputPath, result));
    }

    private static List<String> readLines(Path path) {
        if (!Files.exists(path)) {
            return List.of();
        }
        try {
            return Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            return List.of();
        }
    }

    public static ProcessingResult processLines(List<String> lines) {
        List<RepairOrder> orders = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        double totalHours = 0.0;
        double totalRevenue = 0.0;
        double maxHours = 0.0;
        RepairOrder longestOrder = null;

        for (int i = 0; i < lines.size(); i++) {
            String raw = lines.get(i);
            if (raw == null || raw.isBlank()) {
                errors.add("Рядок " + (i + 1) + ": порожній рядок");
                continue;
            }
            String[] parts = raw.split(";", -1);
            if (parts.length < 5) {
                errors.add("Рядок %d: недостатньо полів".formatted(i + 1));
                continue;
            }

            String customer = parts[0].trim();
            String device = parts[1].trim();
            String hoursText = parts[3].trim().replace(',', '.');
            String amountText = parts[4].trim().replace(',', '.');

            double hours;
            double amount;
            try {
                hours = Double.parseDouble(hoursText);
                amount = Double.parseDouble(amountText);
            } catch (NumberFormatException ex) {
                errors.add("Рядок %d: некоректні числа".formatted(i + 1));
                continue;
            }

            String orderId = "ROW-" + (i + 1);
            try {
                RepairOrder order = createOrder(orderId, customer, device, hours, amount, parts);
                orders.add(order);
                totalHours += hours;
                totalRevenue += order.finalCost();
                if (longestOrder == null || hours > maxHours) {
                    maxHours = hours;
                    longestOrder = order;
                }
            } catch (IllegalArgumentException ex) {
                errors.add("Рядок %d: %s".formatted(i + 1, ex.getMessage()));
            }
        }

        if (orders.isEmpty()) {
            errors.add("У файлі відсутні коректні записи");
            return new ProcessingResult(0, 0.0, 0.0, 0.0, "", List.copyOf(errors));
        }

        String longestLabel = longestOrder.getCustomerName() + " — " + longestOrder.getDevice();
        return new ProcessingResult(
                orders.size(),
                totalHours,
                totalRevenue,
                maxHours,
                longestLabel,
                List.copyOf(errors));
    }

    private static RepairOrder createOrder(
            String orderId,
            String customer,
            String device,
            double hours,
            double amount,
            String[] parts) {
        if (parts.length >= 6 && !parts[5].isBlank()) {
            String kind = parts[5].trim().toUpperCase(Locale.ROOT);
            if ("WARRANTY".equals(kind) || "ГАРАНТІЙНИЙ".equals(kind)) {
                String card = parts.length >= 7 && !parts[6].isBlank() ? parts[6].trim() : "WR-DEFAULT";
                return new WarrantyRepair(orderId, customer, device, hours, amount, card);
            }
            double partsCost = Double.parseDouble(parts[5].trim().replace(',', '.'));
            return new PaidRepair(orderId, customer, device, hours, amount, partsCost);
        }
        if (hours <= 0.0 || amount < 0.0) {
            throw new IllegalArgumentException("Некоректні значення");
        }
        if (hours <= 0.0)
            throw new IllegalArgumentException("Некоректні години");
        return new PaidRepair(orderId, customer, device, 1.0, amount, 0.0);
    }

    public static String formatReport(Path inputPath, ProcessingResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.ROOT, "Файл: %s%n", inputPath));
        sb.append(String.format(Locale.ROOT, "Коректних записів: %d%n", result.validCount()));
        sb.append(String.format(Locale.ROOT, "Сумарний час: %.2f год%n", result.totalHours()));
        sb.append(String.format(Locale.ROOT, "Загальний виторг: %.2f грн%n", result.totalRevenue()));
        sb.append(String.format(Locale.ROOT, "Макс. тривалість: %.2f год%n", result.maxHours()));
        if (!result.longestRepairLabel().isBlank()) {
            sb.append(String.format(Locale.ROOT, "Найдовший ремонт: %s%n", result.longestRepairLabel()));
        }
        if (!result.errors().isEmpty()) {
            sb.append("Помилки:\n");
            for (String error : result.errors()) {
                sb.append("  - ").append(error).append('\n');
            }
        }
        return sb.toString();
    }
}
