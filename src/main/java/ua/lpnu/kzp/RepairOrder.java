package ua.lpnu.kzp;

import java.util.Locale;
import java.util.Objects;

/**
 * Описує замовлення ремонтної майстерні з інкапсульованим станом.
 */
public final class RepairOrder {

    private static final int EXPECTED_FIELDS = 5;

    private final String client;
    private final String device;
    private final String diagnosis;
    private final double hours;
    private final double price;

    /**
     * Створює коректне замовлення після перевірки інваріантів.
     *
     * @param client    клієнт
     * @param device    пристрій
     * @param diagnosis несправність або діагностика
     * @param hours     тривалість ремонту в годинах
     * @param price     вартість ремонту
     */
    public RepairOrder(String client, String device, String diagnosis, double hours, double price) {
        this.client = requireNonBlank(client, "порожнє обов'язкове текстове поле");
        this.device = requireNonBlank(device, "порожнє обов'язкове текстове поле");
        this.diagnosis = requireNonBlank(diagnosis, "порожнє обов'язкове текстове поле");

        if (!Double.isFinite(hours) || !Double.isFinite(price) || hours <= 0.0 || price < 0.0) {
            throw new IllegalArgumentException("недопустиме значення годин або вартості");
        }

        this.hours = hours;
        this.price = price;
    }

    /**
     * Створює замовлення з CSV-рядка формату
     * {@code client;device;diagnosis;hours;price}.
     *
     * @param line вхідний рядок CSV
     * @return коректний об'єкт {@link RepairOrder}
     */
    public static RepairOrder fromCsv(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("порожній рядок");
        }

        String[] fields = line.split(";", -1);
        if (fields.length != EXPECTED_FIELDS) {
            throw new IllegalArgumentException(
                    "очікується %d полів, отримано %d".formatted(EXPECTED_FIELDS, fields.length));
        }

        double parsedHours;
        double parsedPrice;
        try {
            parsedHours = Double.parseDouble(fields[3].trim());
            parsedPrice = Double.parseDouble(fields[4].trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("некоректне числове значення", ex);
        }

        return new RepairOrder(
                fields[0].trim(),
                fields[1].trim(),
                fields[2].trim(),
                parsedHours,
                parsedPrice);
    }

    /** Повертає ім'я клієнта. */
    public String getClient() {
        return client;
    }

    /** Повертає назву пристрою. */
    public String getDevice() {
        return device;
    }

    /** Повертає діагноз. */
    public String getDiagnosis() {
        return diagnosis;
    }

    /** Повертає тривалість ремонту в годинах. */
    public double getHours() {
        return hours;
    }

    /** Повертає вартість ремонту. */
    public double getPrice() {
        return price;
    }

    /** Повертає пару тривалості та вартості як record. */
    public HoursPrice toHoursPrice() {
        return new HoursPrice(hours, price);
    }

    /**
     * Повертає форматоване текстове подання замовлення з {@link Locale#ROOT}.
     */
    @Override
    public String toString() {
        return String.format(
                Locale.ROOT,
                "%s — %s (%s): %.2f год, %.2f",
                client,
                device,
                diagnosis,
                hours,
                price);
    }

    private static String requireNonBlank(String value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return trimmed;
    }
}