import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Account {
    private final String accountId;
    private final String userId;
    private final String pin;
    private BigDecimal balance;
    private final ArrayList<Transaction> transactions;

    public Account(String accountId, String userId, String pin, BigDecimal openingBalance) {
        if (isBlank(accountId) || isBlank(userId)) {
            throw new IllegalArgumentException("Account ID and User ID cannot be empty.");
        }
        if (pin == null || !pin.matches("\\d{4}")) {
            throw new IllegalArgumentException("PIN must contain exactly four digits.");
        }
        if (openingBalance == null || openingBalance.signum() < 0
                || openingBalance.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    "Opening balance must be non-negative with at most two decimal places.");
        }

        this.accountId = accountId;
        this.userId = userId;
        this.pin = pin;
        this.balance = openingBalance.setScale(2, RoundingMode.UNNECESSARY);
        this.transactions = new ArrayList<Transaction>();
    }

    public String getAccountId() {
        return accountId;
    }

    String getUserId() {
        return userId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    public boolean matchesCredentials(String enteredUserId, String enteredPin) {
        return userId.equals(enteredUserId) && pin.equals(enteredPin);
    }

    boolean hasUserId(String candidateUserId) {
        return userId.equals(candidateUserId);
    }

    public void deposit(BigDecimal amount) {
        BigDecimal validAmount = validateAmount(amount);
        balance = balance.add(validAmount);
        transactions.add(new Transaction("DEPOSIT", validAmount, balance, ""));
    }

    public void withdraw(BigDecimal amount) {
        BigDecimal validAmount = validateAmount(amount);
        if (!hasSufficientFunds(validAmount)) {
            throw new IllegalStateException("Insufficient Funds");
        }

        balance = balance.subtract(validAmount);
        transactions.add(new Transaction("WITHDRAWAL", validAmount, balance, ""));
    }

    boolean hasSufficientFunds(BigDecimal amount) {
        return balance.compareTo(amount) >= 0;
    }

    void recordOutgoingTransfer(BigDecimal amount, String recipientId) {
        balance = balance.subtract(amount);
        transactions.add(new Transaction("TRANSFER OUT", amount, balance, "To account " + recipientId));
    }

    void recordIncomingTransfer(BigDecimal amount, String senderId) {
        balance = balance.add(amount);
        transactions.add(new Transaction("TRANSFER IN", amount, balance, "From account " + senderId));
    }

    private BigDecimal validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0
                || amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    "Amount must be positive and have at most two decimal places.");
        }
        return amount.setScale(2, RoundingMode.UNNECESSARY);
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
