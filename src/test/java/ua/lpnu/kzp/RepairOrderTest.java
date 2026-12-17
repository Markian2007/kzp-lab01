package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class RepairOrderTest {

        @Test
        void fromCsvCreatesValidOrder() {
                RepairOrder order = RepairOrder.fromCsv(
                                "Тарас Шевченко;Монітор LG 27;Заміна підсвічування;3.25;2500.00");
                assertEquals("Тарас Шевченко", order.getClient());
                assertEquals("Монітор LG 27", order.getDevice());
                assertEquals("Заміна підсвічування", order.getDiagnosis());
                assertEquals(3.25, order.getHours(), 1e-6);
                assertEquals(2500.00, order.getPrice(), 1e-6);
        }

        @Test
        void constructorRejectsInvalidValues() {
                assertThrows(IllegalArgumentException.class,
                                () -> new RepairOrder(" ", "Монітор", "Дефект", 1.0, 100.0));
                assertThrows(IllegalArgumentException.class,
                                () -> new RepairOrder("Іван", "Монітор", "Дефект", 0.0, 100.0));
                assertThrows(IllegalArgumentException.class,
                                () -> new RepairOrder("Іван", "Монітор", "Дефект", 1.0, -5.0));
        }

        @Test
        void fromCsvRejectsBadFormatOrNumber() {
                assertThrows(IllegalArgumentException.class,
                                () -> RepairOrder.fromCsv("Тарас;Монітор;Дефект;1.0"));
                assertThrows(IllegalArgumentException.class,
                                () -> RepairOrder.fromCsv("Тарас;Монітор;Дефект;abc;100.0"));
        }

        @Test
        void hoursPriceRecordSupportsValueEquality() {
                HoursPrice first = new HoursPrice(3.25, 2500.00);
                HoursPrice second = new HoursPrice(3.25, 2500.00);
                assertEquals(first, second);
                assertEquals(3.25, first.hours(), 1e-6);
        }
}