package ua.lpnu.kzp;

/**
 * Гарантійне замовлення на ремонт.
 */
public final class WarrantyRepair extends RepairOrder {
    private final String warrantyCardCode;

    /**
     * Створює гарантійне замовлення.
     *
     * @param orderId          ідентифікатор замовлення
     * @param customerName     ім'я клієнта
     * @param device           опис пристрою
     * @param hours            тривалість робіт у годинах
     * @param hourlyRate       базова ставка за годину
     * @param warrantyCardCode код гарантійного талона
     */
    public WarrantyRepair(
            String orderId,
            String customerName,
            String device,
            double hours,
            double hourlyRate,
            String warrantyCardCode) {
        super(orderId, customerName, device, RepairKind.WARRANTY, hours, hourlyRate);
        if (warrantyCardCode == null || warrantyCardCode.isBlank()) {
            throw new IllegalArgumentException("Код гарантійного талона не може бути порожнім");
        }
        this.warrantyCardCode = warrantyCardCode.trim();
    }

    /**
     * Повертає код гарантійного талона.
     *
     * @return код гарантійного талона
     */
    public String getWarrantyCardCode() {
        return warrantyCardCode;
    }

    @Override
    public double finalCost() {
        return 0.0;
    }
}