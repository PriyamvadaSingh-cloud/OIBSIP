import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class ATM {
    private static final NumberFormat CURRENCY_FORMAT =
            NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
    private static final int MAX_LOGIN_ATTEMPTS = 3;

    private final Bank bank;
    private final Scanner scanner;

    public ATM(Bank bank, Scanner scanner) {
        if (bank == null || scanner == null) {
            throw new IllegalArgumentException("Bank and scanner are required.");
        }
        this.bank = bank;
        this.scanner = scanner;
    }

    public void start() {
        System.out.println("====================================");
        System.out.println("          Welcome to the ATM");
        System.out.println("====================================");

        Account account = login();
        if (account == null) {
            System.out.println("Access denied. The application will now close.");
            return;
        }

        System.out.println("\nLogin successful. Welcome!");
        boolean running = true;
        while (running) {
            displayMenu();
            String choice = readLine("Select an option: ");
            if (choice == null) {
                break;
            }

            switch (choice) {
                case "1":
                    showTransactionHistory(account);
                    break;
                case "2":
                    withdraw(account);
                    break;
                case "3":
                    deposit(account);
                    break;
                case "4":
                    transfer(account);
                    break;
                case "5":
                    running = false;
                    System.out.println("Thank you for using the ATM. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please select an option from 1 to 5.");
                    break;
            }
        }
    }

    private Account login() {
        for (int attempt = 1; attempt <= MAX_LOGIN_ATTEMPTS; attempt++) {
            System.out.println("\nLogin attempt " + attempt + " of " + MAX_LOGIN_ATTEMPTS);
            String userId = readLine("User ID: ");
            if (userId == null) {
                return null;
            }
            String pin = readLine("PIN: ");
            if (pin == null) {
                return null;
            }

            Account account = bank.authenticate(userId, pin);
            if (account != null) {
                return account;
            }

            System.out.println("Incorrect User ID or PIN.");
        }
        return null;
    }

    private void displayMenu() {
        System.out.println("\n====================================");
        System.out.println("              ATM MENU");
        System.out.println("====================================");
        System.out.println("1. Transaction History");
        System.out.println("2. Withdraw");
        System.out.println("3. Deposit");
        System.out.println("4. Transfer");
        System.out.println("5. Quit");
        System.out.println("====================================");
    }

    private void showTransactionHistory(Account account) {
        List<Transaction> transactions = account.getTransactions();
        System.out.println("\n========== TRANSACTION HISTORY ==========");
        if (transactions.isEmpty()) {
            System.out.println("No transactions have been made yet.");
        } else {
            for (int i = 0; i < transactions.size(); i++) {
                System.out.println((i + 1) + ". " + transactions.get(i));
            }
        }
        System.out.println("==========================================");
    }

    private void withdraw(Account account) {
        BigDecimal amount = readPositiveAmount("Enter withdrawal amount: ");
        if (amount == null) {
            return;
        }

        System.out.println("Current balance: " + CURRENCY_FORMAT.format(account.getBalance()));
        try {
            account.withdraw(amount);
            System.out.println("Withdrawal successful. New balance: "
                    + CURRENCY_FORMAT.format(account.getBalance()));
        } catch (IllegalStateException exception) {
            System.out.println(exception.getMessage());
        } catch (IllegalArgumentException exception) {
            System.out.println("Withdrawal failed: " + exception.getMessage());
        }
    }

    private void deposit(Account account) {
        BigDecimal amount = readPositiveAmount("Enter deposit amount: ");
        if (amount == null) {
            return;
        }

        try {
            account.deposit(amount);
            System.out.println("Deposit successful. New balance: "
                    + CURRENCY_FORMAT.format(account.getBalance()));
        } catch (IllegalArgumentException exception) {
            System.out.println("Deposit failed: " + exception.getMessage());
        }
    }

    private void transfer(Account sender) {
        String recipientId = readLine("Enter recipient account ID: ");
        if (recipientId == null) {
            return;
        }

        BigDecimal amount = readPositiveAmount("Enter transfer amount: ");
        if (amount == null) {
            return;
        }

        Account recipient = bank.findAccount(recipientId);
        if (recipient == null) {
            System.out.println("Recipient account not found.");
            return;
        }
        if (recipient == sender) {
            System.out.println("You cannot transfer money to the same account.");
            return;
        }

        System.out.println("Current balance: " + CURRENCY_FORMAT.format(sender.getBalance()));
        try {
            bank.transfer(sender.getAccountId(), recipientId, amount);
            System.out.println("Transfer successful. New balance: "
                    + CURRENCY_FORMAT.format(sender.getBalance()));
        } catch (IllegalStateException exception) {
            System.out.println(exception.getMessage());
        } catch (IllegalArgumentException exception) {
            System.out.println("Transfer failed: " + exception.getMessage());
        }
    }

    private BigDecimal readPositiveAmount(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (input == null) {
                return null;
            }
            if (!input.matches("\\d+(\\.\\d{1,2})?")) {
                System.out.println("Invalid amount. Enter a positive number with up to two decimal places.");
                continue;
            }

            try {
                BigDecimal amount = new BigDecimal(input);
                if (amount.signum() <= 0) {
                    System.out.println("Amount must be greater than zero.");
                    continue;
                }
                return amount;
            } catch (NumberFormatException exception) {
                System.out.println("Invalid amount. Please try again.");
            }
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }
}
