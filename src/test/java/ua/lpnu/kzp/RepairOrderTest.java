package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RepairOrderTest {

    @Test
    void subtypesCalculateFinalCostPolymorphically() {
        RepairOrder warranty = new WarrantyRepair("ORD-1", "Олена Коваль", "Ноутбук", 1.5, 800.0, "WR-01");
        RepairOrder paid = new PaidRepair("ORD-2", "Тарас Шевченко", "Монітор", 2.0, 1000.0, 500.0);

        List<RepairOrder> orders = List.of(warranty, paid);
        double total = orders.stream().mapToDouble(RepairOrder::finalCost).sum();

        assertEquals(0.0, warranty.finalCost(), 1e-6);
        assertEquals(2500.0, paid.finalCost(), 1e-6);
        assertEquals(2500.0, total, 1e-6);
    }

    @Test
    void equalOrdersDeduplicateInHashSet() {
        RepairOrder first = new PaidRepair("ORD-2", "Клієнт А", "Пристрій", 1.0, 500.0, 200.0);
        RepairOrder duplicate = new PaidRepair("ORD-2", "Клієнт Б", "Інший опис", 3.0, 900.0, 100.0);

        assertEquals(first, duplicate);
        assertEquals(first.hashCode(), duplicate.hashCode());

        Set<RepairOrder> unique = new HashSet<>(List.of(first, duplicate));
        assertEquals(1, unique.size());
    }

    @Test
    void differentSubtypesAreNotEqualEvenWithSameOrderId() {
        RepairOrder warranty = new WarrantyRepair("ORD-10", "Клієнт", "Ноутбук", 1.0, 500.0, "WR-10");
        RepairOrder paid = new PaidRepair("ORD-10", "Клієнт", "Ноутбук", 1.0, 500.0, 100.0);

        assertNotEquals(warranty, paid);
    }

    @Test
    void enumLabelsMatchExpectedText() {
        assertEquals("гарантійний", RepairKind.WARRANTY.label());
        assertEquals("платний", RepairKind.PAID.label());
    }

    @Test
    void validationRejectsInvalidCommonAndSpecificFields() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new WarrantyRepair(" ", "Клієнт", "Пристрій", 1.0, 500.0, "WR-1"));
        assertThrows(
                IllegalArgumentException.class,
                () -> new PaidRepair("ORD-3", "Клієнт", "Пристрій", 0.0, 500.0, 100.0));
        assertThrows(
                IllegalArgumentException.class,
                () -> new WarrantyRepair("ORD-4", "Клієнт", "Пристрій", 1.0, 500.0, ""));
        assertThrows(
                IllegalArgumentException.class,
                () -> new PaidRepair("ORD-5", "Клієнт", "Пристрій", 1.0, 500.0, -5.0));
    }
}