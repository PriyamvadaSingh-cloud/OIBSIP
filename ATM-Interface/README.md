# ATM Interface

A beginner-friendly, console-based ATM simulation developed with Core Java and object-oriented programming. Users can authenticate with a User ID and PIN, manage their own account, transfer money to another account, and view a timestamped transaction history.

**Internship:** Oasis Infobyte Java Development Internship – Task 3

> This is an educational demo. Credentials and balances are stored only in memory and are not secure for real banking.

## Features

- Login with a User ID and PIN; access is denied after three incorrect attempts.
- Display the five-option ATM menu: Transaction History, Withdraw, Deposit, Transfer, and Quit.
- Deposit and withdraw positive amounts with up to two decimal places.
- Display the current balance before withdrawal and transfer.
- Reject withdrawals and transfers with the exact message `Insufficient Funds` when funds are inadequate.
- Transfer between registered accounts, reject self-transfers, and report a missing recipient.
- Record deposits, withdrawals, outgoing transfers, and incoming transfers in each account's history.
- Display transaction type, amount, date/time, balance after the transaction, and transfer account details.
- Format monetary amounts as Indian Rupees.
- Handle invalid menu and amount input without terminating unexpectedly.

## Technologies

- Core Java (Java 8 or later)
- `ArrayList<Transaction>` for each account's history
- `LinkedHashMap<String, Account>` for the bank's accounts
- `BigDecimal` for precise monetary calculations
- Java `Scanner`, date/time, and currency formatting APIs
- No external libraries or database

## Project structure

```text
ATM-Interface/
├── src/
│   ├── ATM.java
│   ├── Account.java
│   ├── Transaction.java
│   ├── Bank.java
│   └── Main.java
├── README.md
└── .gitignore
```

## The five classes

- **`Main`** creates the bank, registers the demo accounts, and starts the ATM.
- **`ATM`** prompts for login, limits failed attempts, displays the menu, reads and validates input, and coordinates the user's operations.
- **`Account`** encapsulates account credentials, balance, and an `ArrayList<Transaction>`. It validates deposits and withdrawals and records balance changes.
- **`Transaction`** stores the transaction type, amount, date/time, resulting balance, and optional transfer details.
- **`Bank`** stores accounts in a `LinkedHashMap`, finds accounts, authenticates users, and validates transfers before changing either account.

## Object-oriented concepts

- **Encapsulation:** Account state is private and is accessed or changed through methods. The transaction history is exposed as an unmodifiable list.
- **Abstraction:** `ATM` presents simple operations while `Bank` and `Account` manage the banking rules.
- **Composition:** A `Bank` contains accounts, and each `Account` maintains its transaction objects.
- **Polymorphism:** `Transaction` overrides `toString()` to provide a readable transaction-history entry.
- **Inheritance:** Not used; the project has no natural inheritance relationship that improves this example.

## Compile and run

Install a JDK (Java 8 or later), and ensure both `java` and `javac` are available in the VS Code PowerShell terminal. From the workspace root, run:

```powershell
Set-Location .\ATM-Interface
New-Item -ItemType Directory -Force -Path .\out | Out-Null
$sources = Get-ChildItem -Path .\src -Filter *.java -File | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d .\out $sources
java -cp .\out Main
```

The compiled classes go into `out`, which is ignored by Git.

## Demo credentials

**Sender / primary account**

- User ID: `123456789`
- PIN: `1234`
- Account ID: `123456789`
- Starting balance: `₹10,000.00`

**Recipient / second account**

- User ID: `987654321`
- PIN: `5678`
- Account ID: `987654321`
- Starting balance: `₹5,000.00`

Both demo accounts can log in. The application starts with the primary account data listed above. Account balances and history reset when the application is restarted. These credentials are for demonstration only.

## Sample output

### Successful transfer

```text
Login successful. Welcome!
1. Transaction History
2. Withdraw
3. Deposit
4. Transfer
5. Quit
Select an option: 4
Enter recipient account ID: 987654321
Enter transfer amount: 1500
Current balance: ₹10,000.00
Transfer successful. New balance: ₹8,500.00
```

The sender's history records `TRANSFER OUT` with the recipient account ID and the sender's resulting balance. The recipient's history records `TRANSFER IN` with the sender account ID and the recipient's resulting balance.

### Insufficient funds

```text
Select an option: 4
Enter recipient account ID: 987654321
Enter transfer amount: 20000
Current balance: ₹10,000.00
Insufficient Funds
```

An insufficient-funds withdrawal displays the same `Insufficient Funds` message. An unsuccessful withdrawal or transfer does not change the affected account balances or transaction history.
