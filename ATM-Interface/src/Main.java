import java.math.BigDecimal;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Bank bank = new Bank();
        bank.addAccount(new Account(
                "123456789",
                "123456789",
                "1234",
                new BigDecimal("10000.00")
        ));
        bank.addAccount(new Account(
                "987654321",
                "987654321",
                "5678",
                new BigDecimal("5000.00")
        ));

        ATM atm = new ATM(bank, new Scanner(System.in));
        atm.start();
    }
}
