package ua.lpnu.kzp;

import java.util.Objects;

/**
 * Базовий тип замовлення на ремонт у майстерні.
 */
public abstract class RepairOrder {
    private final String orderId;
    private final String customerName;
    private final String device;
    private final RepairKind kind;
    private final double hours;
    private final double hourlyRate;

    /**
     * Створює замовлення з перевіреними спільними полями.
     *
     * @param orderId      ідентифікатор замовлення
     * @param customerName ім'я клієнта
     * @param device       опис пристрою або поломки
     * @param kind         категорія ремонту
     * @param hours        тривалість робіт у годинах
     * @param hourlyRate   базова ставка за годину
     */
    protected RepairOrder(
            String orderId,
            String customerName,
            String device,
            RepairKind kind,
            double hours,
            double hourlyRate) {
        this.orderId = requireNonBlank(orderId, "Ідентифікатор замовлення не може бути порожнім");
        this.customerName = requireNonBlank(customerName, "Ім'я клієнта не може бути порожнім");
        this.device = requireNonBlank(device, "Опис пристрою не може бути порожнім");
        this.kind = Objects.requireNonNull(kind, "Категорія ремонту не може бути null");
        if (!Double.isFinite(hours) || hours <= 0.0) {
            throw new IllegalArgumentException("Тривалість робіт має бути додатною");
        }
        if (!Double.isFinite(hourlyRate) || hourlyRate < 0.0) {
            throw new IllegalArgumentException("Ставка не може бути від'ємною");
        }
        this.hours = hours;
        this.hourlyRate = hourlyRate;
    }

    private static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    public final String getOrderId() {
        return orderId;
    }

    public final String getCustomerName() {
        return customerName;
    }

    public final String getDevice() {
        return device;
    }

    public final RepairKind getKind() {
        return kind;
    }

    public final double getHours() {
        return hours;
    }

    public final double getHourlyRate() {
        return hourlyRate;
    }

    /**
     * Базова вартість робіт без урахування правил підтипу.
     *
     * @return базова вартість
     */
    protected final double baseCost() {
        return hours * hourlyRate;
    }

    /**
     * Обчислює остаточну вартість замовлення згідно з правилами підтипу.
     *
     * @return остаточна вартість
     */
    public abstract double finalCost();

    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        RepairOrder that = (RepairOrder) other;
        return orderId.equals(that.orderId);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(getClass(), orderId);
    }
}