package ua.lpnu.kzp;

/**
 * Незмінне допоміжне значення тривалості та вартості ремонту.
 *
 * @param hours тривалість у годинах
 * @param price вартість ремонту
 */
public record HoursPrice(double hours, double price) {

    /** Перевіряє коректність значень тривалості та вартості. */
    public HoursPrice {
        if (!Double.isFinite(hours) || hours < 0.0) {
            throw new IllegalArgumentException("Тривалість має бути скінченною та не від'ємною");
        }
        if (!Double.isFinite(price) || price < 0.0) {
            throw new IllegalArgumentException("Вартість має бути скінченною та не від'ємною");
        }
    }
}