package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StorageTest {
    @TempDir
    Path tempDir;

    @Test
    void repositorySnapshotAndPredicateSearch() {
        Repository<RepairOrderRecord> repo = new Repository<>();
        RepairOrderRecord r1 = new RepairOrderRecord(
                "Іван Петренко", "Ноутбук ASUS", "Заміна кулера",
                LocalDate.of(2026, 5, 10), 1450.0, RepairKind.PAID);
        repo.add(r1);
        assertEquals(1, repo.all().size());
        assertEquals(1, repo.find(r -> r.kind() == RepairKind.PAID).size());
        assertThrows(UnsupportedOperationException.class, () -> repo.all().add(r1));
    }

    @Test
    void roundTripEscapesCommaAndMultiline() throws Exception {
        List<RepairOrderRecord> original = List.of(
                new RepairOrderRecord("Тарас Шевченко", "Монітор LG", "Смуги, мерехтіння",
                        LocalDate.of(2026, 5, 11), 900.0, RepairKind.WARRANTY),
                new RepairOrderRecord("Олена Коваль", "ПК Dell", "Рядок 1\nРядок 2",
                        LocalDate.of(2026, 5, 12), 2100.0, RepairKind.PAID));
        Path csvPath = tempDir.resolve("orders.csv");
        CsvExporter.write(csvPath, RepairOrderRecord.class, original);

        String raw = Files.readString(csvPath, StandardCharsets.UTF_8);
        List<List<String>> rows = CsvParser.parseDocument(raw);
        List<RepairOrderRecord> restored = rows.stream()
                .skip(1)
                .map(fields -> {
                    try {
                        return RepairOrderRecord.fromFields(fields);
                    } catch (DataStorageException ex) {
                        throw new IllegalStateException(ex);
                    }
                })
                .toList();

        assertTrue(raw.contains("\"Смуги, мерехтіння\""));
        assertTrue(raw.contains("\"Рядок 1\nРядок 2\""));
        assertEquals(original, restored);
    }

    @Test
    void invalidCsvAndFileErrorKeepCause() throws Exception {
        assertThrows(DataStorageException.class, () -> RepairOrderRecord.fromCsv("bad,row"));
        Path dir = tempDir.resolve("as-dir");
        Files.createDirectory(dir);
        DataStorageException ex = assertThrows(
                DataStorageException.class,
                () -> CsvExporter.write(dir, RepairOrderRecord.class, List.of()));
        assertTrue(ex.getCause() instanceof java.io.IOException);
    }
}