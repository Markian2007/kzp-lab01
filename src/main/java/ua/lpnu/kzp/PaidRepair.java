package ua.lpnu.kzp;

/**
 * Платне замовлення на ремонт.
 */
public final class PaidRepair extends RepairOrder {
    private final double partsCost;

    /**
     * Створює платне замовлення на ремонт.
     *
     * @param orderId      ідентифікатор замовлення
     * @param customerName ім'я клієнта
     * @param device       опис пристрою
     * @param hours        тривалість робіт у годинах
     * @param hourlyRate   базова ставка за годину
     * @param partsCost    вартість запчастин
     */
    public PaidRepair(
            String orderId,
            String customerName,
            String device,
            double hours,
            double hourlyRate,
            double partsCost) {
        super(orderId, customerName, device, RepairKind.PAID, hours, hourlyRate);
        if (!Double.isFinite(partsCost) || partsCost < 0.0) {
            throw new IllegalArgumentException("Вартість запчастин не може бути від'ємною");
        }
        this.partsCost = partsCost;
    }

    /**
     * Повертає вартість запчастин.
     *
     * @return вартість запчастин
     */
    public double getPartsCost() {
        return partsCost;
    }

    @Override
    public double finalCost() {
        return baseCost() + partsCost;
    }
}