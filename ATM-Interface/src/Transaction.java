import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Transaction {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm:ss a");

    private final String type;
    private final BigDecimal amount;
    private final BigDecimal balanceAfter;
    private final LocalDateTime dateTime;
    private final String details;

    public Transaction(String type, BigDecimal amount, BigDecimal balanceAfter, String details) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.details = details;
        this.dateTime = LocalDateTime.now();
    }

    @Override
    public String toString() {
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
        String transaction = String.format(
                "%s | %-8s | Amount: %s | Balance after: %s",
                dateTime.format(DATE_FORMAT),
                type,
                currencyFormat.format(amount),
                currencyFormat.format(balanceAfter)
        );
        if (!details.isEmpty()) {
            transaction += " | " + details;
        }
        return transaction;
    }
}
