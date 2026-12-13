import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;

public class Bank {
    private final Map<String, Account> accounts;

    public Bank() {
        this.accounts = new LinkedHashMap<String, Account>();
    }

    public void addAccount(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null.");
        }
        if (accounts.containsKey(account.getAccountId())) {
            throw new IllegalArgumentException("An account with that ID already exists.");
        }
        for (Account existing : accounts.values()) {
            if (existing.hasUserId(account.getUserId())) {
                throw new IllegalArgumentException("A user with that ID already exists.");
            }
        }
        accounts.put(account.getAccountId(), account);
    }

    public Account findAccount(String accountId) {
        return accounts.get(accountId);
    }

    public Account authenticate(String userId, String pin) {
        for (Account account : accounts.values()) {
            if (account.matchesCredentials(userId, pin)) {
                return account;
            }
        }
        return null;
    }

    public void transfer(String senderAccountId, String recipientAccountId, BigDecimal amount) {
        Account sender = findAccount(senderAccountId);
        Account recipient = findAccount(recipientAccountId);
        if (sender == null) {
            throw new IllegalArgumentException("Sender account not found.");
        }
        if (recipient == null) {
            throw new IllegalArgumentException("Recipient account not found.");
        }
        if (sender == recipient) {
            throw new IllegalArgumentException("You cannot transfer money to the same account.");
        }

        BigDecimal validAmount = validateTransferAmount(amount);
        if (!sender.hasSufficientFunds(validAmount)) {
            throw new IllegalStateException("Insufficient Funds");
        }

        sender.recordOutgoingTransfer(validAmount, recipientAccountId);
        recipient.recordIncomingTransfer(validAmount, senderAccountId);
    }

    private BigDecimal validateTransferAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0
                || amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    "Transfer amount must be positive and have at most two decimal places.");
        }
        return amount.setScale(2, RoundingMode.UNNECESSARY);
    }
}
