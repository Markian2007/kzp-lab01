package ua.lpnu.kzp;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/** Запис замовлення на ремонт для CSV-експорту та round-trip перевірки. */
public final class RepairOrderRecord {
    @CsvColumn("вартість")
    private final double cost;

    @CsvColumn("клієнт")
    private final String customer;

    @CsvColumn("дата")
    private final LocalDate date;

    @CsvColumn("пристрій")
    private final String device;

    @CsvColumn("несправність")
    private final String fault;

    @CsvColumn("вид")
    private final RepairKind kind;

    /** Створює перевірений запис замовлення. */
    public RepairOrderRecord(
            String customer,
            String device,
            String fault,
            LocalDate date,
            double cost,
            RepairKind kind) {
        if (customer == null || customer.isBlank() || device == null || device.isBlank()) {
            throw new IllegalArgumentException("Клієнт і пристрій не можуть бути порожніми");
        }
        if (fault == null || fault.isBlank()) {
            throw new IllegalArgumentException("Несправність не може бути порожньою");
        }
        if (date == null || kind == null || Double.isNaN(cost) || cost < 0.0) {
            throw new IllegalArgumentException("Некоректні дані замовлення");
        }
        this.customer = customer;
        this.device = device;
        this.fault = fault;
        this.date = date;
        this.cost = cost;
        this.kind = kind;
    }

    /** Розбирає один CSV-рядок у порядку відсортованих @CsvColumn-полів. */
    public static RepairOrderRecord fromCsv(String line) throws DataStorageException {
        return fromFields(CsvParser.parse(line));
    }

    /** Відновлює запис із розібраних полів. */
    static RepairOrderRecord fromFields(List<String> fields) throws DataStorageException {
        if (fields.size() != 6) {
            throw new DataStorageException("Очікується 6 полів CSV");
        }
        try {
            double cost = Double.parseDouble(fields.get(0));
            String customer = fields.get(1);
            LocalDate date = LocalDate.parse(fields.get(2));
            String device = fields.get(3);
            String fault = fields.get(4);
            RepairKind kind = RepairKind.valueOf(fields.get(5));
            return new RepairOrderRecord(customer, device, fault, date, cost, kind);
        } catch (RuntimeException ex) {
            throw new DataStorageException("Некоректний рядок замовлення", ex);
        }
    }

    public String customer() { return customer; }
    public LocalDate date() { return date; }
    public RepairKind kind() { return kind; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RepairOrderRecord that)) return false;
        return Double.compare(that.cost, cost) == 0
                && customer.equals(that.customer)
                && date.equals(that.date)
                && device.equals(that.device)
                && fault.equals(that.fault)
                && kind == that.kind;
    }

    @Override
    public int hashCode() {
        return Objects.hash(cost, customer, date, device, fault, kind);
    }
}
