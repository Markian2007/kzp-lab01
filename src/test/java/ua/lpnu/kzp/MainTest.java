package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class MainTest {
    @Test
    void versionContainsProjectVersionAndBuildNumber() {
        String version = BuildInfo.version();
        assertTrue(
                version.matches("\\d+\\.\\d+\\.\\d+\\+[\\w.-]+"),
                "Неочікуваний формат версії: %s".formatted(version)
        );
    }

    @Test
    void processesValidAndInvalidUkrainianRecords() {
        List<String> lines = List.of(
                "Іван Коваленко;Ноутбук;Заміна термопасти;1.5;1200.00",
                "Олена Мельник;Смартфон;Заміна дисплея;2.5;3000.00",
                "",
                "Тарас;Монітор;Поломка;abc;500.00",
                "Марія;Планшет;Батарея;-1.0;400.00",
                "Оксана;Кавомашина;Чистка;1.0"
        );

        Main.ProcessingResult result = Main.processLines(lines);

        assertEquals(2, result.validCount());
        assertEquals(4.0, result.totalHours(), 0.0001);
        assertEquals(4200.0, result.totalRevenue(), 0.0001);
        assertEquals(2.5, result.maxHours(), 0.0001);
        assertEquals("Олена Мельник — Смартфон", result.longestRepairLabel());
        assertEquals(4, result.errors().size());
    }

    @Test
    void handlesEmptyOrAllInvalidFile() {
        Main.ProcessingResult result = Main.processLines(List.of("   ", "один;два"));

        assertEquals(0, result.validCount());
        assertEquals(0.0, result.totalHours(), 0.0001);
        assertEquals(0.0, result.totalRevenue(), 0.0001);
        assertEquals(0.0, result.maxHours(), 0.0001);
        assertTrue(result.errors().stream().anyMatch(msg -> msg.contains("відсутні коректні записи")));
    }

    @Test
    void reportFormattingUsesDotDecimalSeparator() {
        Main.ProcessingResult result = new Main.ProcessingResult(
                1, 1.5, 1250.75, 1.5, "Іван — Ноутбук", List.of()
        );
        String report = Main.formatReport(Path.of("data", "input.csv"), result);
        assertTrue(report.contains("1250.75"));
        assertTrue(report.contains("1.50"));
    }
}