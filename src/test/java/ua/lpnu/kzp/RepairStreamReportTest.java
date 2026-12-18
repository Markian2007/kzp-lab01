package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class RepairStreamReportTest {

    private static final class TestRepairOrder extends RepairOrder {
        private final double cost;

        TestRepairOrder(
                String orderId,
                String customerName,
                String device,
                RepairKind kind,
                double hours,
                double hourlyRate,
                double cost) {
            super(orderId, customerName, device, kind, hours, hourlyRate);
            this.cost = cost;
        }

        @Override
        public double finalCost() {
            return cost;
        }
    }

    private final List<RepairOrder> sampleOrders = List.of(
            new TestRepairOrder("ORD-2", "Іван", "Ноутбук", RepairKind.PAID, 2.0, 500.0, 1500.0),
            new TestRepairOrder("ORD-1", "Олена", "Телефон", RepairKind.WARRANTY, 1.0, 400.0, 1500.0),
            new TestRepairOrder("ORD-3", "Іван", "Принтер", RepairKind.PAID, 4.0, 500.0, 3200.0),
            new TestRepairOrder("ORD-4", "Петро", "Монітор", RepairKind.WARRANTY, 2.0, 400.0, 800.0));

    @Test
    void filtersByMinHoursIncludingBoundary() {
        List<RepairOrder> result = RepairStreamReport.filterByMinHours(sampleOrders, 2.0);
        assertEquals(List.of("ORD-2", "ORD-3", "ORD-4"),
                result.stream().map(RepairOrder::getOrderId).toList());
    }

    @Test
    void returnsDistinctSortedDevices() {
        assertEquals(List.of("Монітор", "Ноутбук", "Принтер", "Телефон"),
                RepairStreamReport.devices(sampleOrders));
    }

    @Test
    void groupsCostByKindAndSummarizes() {
        Map<RepairKind, Double> byKind = RepairStreamReport.costByKind(sampleOrders);
        assertEquals(4700.0, byKind.get(RepairKind.PAID), 1e-6);
        assertEquals(2300.0, byKind.get(RepairKind.WARRANTY), 1e-6);

        var stats = RepairStreamReport.costStatistics(sampleOrders);
        assertEquals(4, stats.getCount());
        assertEquals(7000.0, stats.getSum(), 1e-6);
        assertEquals(800.0, stats.getMin(), 1e-6);
        assertEquals(3200.0, stats.getMax(), 1e-6);
    }

    @Test
    void topOrderIdsRespectsTieBreakerAndLimits() {
        assertEquals(List.of("ORD-3", "ORD-1", "ORD-2"),
                RepairStreamReport.topOrderIdsByCost(sampleOrders, 3));
        assertEquals(List.of(), RepairStreamReport.topOrderIdsByCost(sampleOrders, 0));
        assertEquals(4, RepairStreamReport.topOrderIdsByCost(sampleOrders, 10).size());
        assertThrows(IllegalArgumentException.class,
                () -> RepairStreamReport.topOrderIdsByCost(sampleOrders, -1));
    }

    @Test
    void findsFirstByCustomerOrEmpty() {
        Optional<RepairOrder> found = RepairStreamReport.findFirstByCustomer(sampleOrders, "Іван");
        assertTrue(found.isPresent());
        assertEquals("ORD-2", found.get().getOrderId());

        assertTrue(RepairStreamReport.findFirstByCustomer(sampleOrders, "Невідомий").isEmpty());
    }

    @Test
    void handlesEmptyInputWithoutMutatingSource() {
        List<RepairOrder> snapshot = List.copyOf(sampleOrders);
        RepairStreamReport.filterByMinHours(sampleOrders, 1.0);
        RepairStreamReport.devices(sampleOrders);
        RepairStreamReport.costByKind(sampleOrders);
        RepairStreamReport.costStatistics(sampleOrders);
        RepairStreamReport.topOrderIdsByCost(sampleOrders, 2);
        RepairStreamReport.findFirstByCustomer(sampleOrders, "Іван");
        assertEquals(snapshot, sampleOrders);

        assertEquals(0, RepairStreamReport.costStatistics(List.of()).getCount());
        assertTrue(RepairStreamReport.findFirstByCustomer(List.of(), "Іван").isEmpty());
    }
}