package ua.lpnu.kzp;

import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Набір чистих потокових запитів Stream API для замовлень на ремонт.
 */
public final class RepairStreamReport {

    private RepairStreamReport() {
    }

    /**
     * Відбирає замовлення з тривалістю робіт не меншою за вказаний поріг.
     *
     * @param orders   колекція замовлень
     * @param minHours поріг годин (має бути скінченним і невід'ємним)
     * @return список відібраних замовлень
     */
    public static List<RepairOrder> filterByMinHours(List<RepairOrder> orders, double minHours) {
        if (!Double.isFinite(minHours) || minHours < 0.0) {
            throw new IllegalArgumentException("Поріг годин має бути скінченним і невід'ємним");
        }
        return streamOf(orders)
                .filter(order -> order.getHours() >= minHours)
                .toList();
    }

    /**
     * Повертає відсортований список унікальних назв пристроїв.
     *
     * @param orders колекція замовлень
     * @return список пристроїв
     */
    public static List<String> devices(List<RepairOrder> orders) {
        return streamOf(orders)
                .map(RepairOrder::getDevice)
                .distinct()
                .sorted()
                .toList();
    }

    /**
     * Групує суму кінцевої вартості замовлень за категорією ремонту.
     *
     * @param orders колекція замовлень
     * @return карта категорія -> сума вартості
     */
    public static Map<RepairKind, Double> costByKind(List<RepairOrder> orders) {
        return streamOf(orders)
                .collect(Collectors.groupingBy(
                        RepairOrder::getKind,
                        () -> new EnumMap<>(RepairKind.class),
                        Collectors.summingDouble(RepairOrder::finalCost)));
    }

    /**
     * Повертає зведену статистику кінцевої вартості замовлень.
     *
     * @param orders колекція замовлень
     * @return статистика вартості
     */
    public static DoubleSummaryStatistics costStatistics(List<RepairOrder> orders) {
        return streamOf(orders)
                .collect(Collectors.summarizingDouble(RepairOrder::finalCost));
    }

    /**
     * Повертає ідентифікатори топ-N замовлень за вартістю (спадання) та orderId
     * (зростання).
     *
     * @param orders колекція замовлень
     * @param limit  кількість елементів (>= 0)
     * @return список ідентифікаторів
     */
    public static List<String> topOrderIdsByCost(List<RepairOrder> orders, int limit) {
        if (limit < 0) {
            throw new IllegalArgumentException("Ліміт не може бути від'ємним");
        }
        Comparator<RepairOrder> byCostDescThenId = Comparator
                .comparingDouble(RepairOrder::finalCost)
                .reversed()
                .thenComparing(RepairOrder::getOrderId);

        return streamOf(orders)
                .sorted(byCostDescThenId)
                .limit(limit)
                .map(RepairOrder::getOrderId)
                .toList();
    }

    /**
     * Шукає перше замовлення за іменем клієнта.
     *
     * @param orders       колекція замовлень
     * @param customerName ім'я клієнта
     * @return Optional із замовленням або порожній Optional
     */
    public static Optional<RepairOrder> findFirstByCustomer(List<RepairOrder> orders, String customerName) {
        Objects.requireNonNull(customerName, "Ім'я клієнта не може бути null");
        String normalized = customerName.trim();
        return streamOf(orders)
                .filter(order -> order.getCustomerName().equals(normalized))
                .findFirst();
    }

    private static Stream<RepairOrder> streamOf(List<RepairOrder> orders) {
        return Objects.requireNonNull(orders, "Список замовлень не може бути null").stream();
    }
}