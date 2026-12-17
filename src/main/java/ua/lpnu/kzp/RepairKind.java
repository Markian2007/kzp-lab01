package ua.lpnu.kzp;

/**
 * Категорія замовлення в ремонтній майстерні.
 */
public enum RepairKind {
    WARRANTY("гарантійний"),
    PAID("платний");

    private final String label;

    RepairKind(String label) {
        this.label = label;
    }

    /**
     * Повертає текстове подання категорії для звіту.
     *
     * @return підпис категорії
     */
    public String label() {
        return label;
    }
}