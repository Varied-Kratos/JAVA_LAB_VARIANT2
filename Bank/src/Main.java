import java.util.*;
import java.io.*;
import java.text.DecimalFormat;

public class Main {
    private static ArrayList<BankAccount> accounts = new ArrayList<>();
    private static ArrayList<Person> persons = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);
    private static DecimalFormat df = new DecimalFormat("#.##");
    private static Person currentUser = null;


    private static HashMap<String, BankAccount> accountByNumber = new HashMap<>();

    public static void main(String[] args) {
        loadData();

        // Аутентификация пользователя
        if (!authenticateUser()) {
            System.out.println("Authentication failed. Exiting...");
            return;
        }

        while (true) {
            printMainMenu();
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    createNewUser();
                    break;
                case 2:
                    createAccount();
                    break;
                case 3:
                    searchAccounts();
                    break;
                case 4:
                    depositMoney();
                    break;
                case 5:
                    withdrawMoney();
                    break;
                case 6:
                    transferMoney();
                    break;
                case 7:
                    showBalance();
                    break;
                case 8:
                    showTransactions();
                    break;
                case 9:
                    showAllAccounts();
                    break;
                case 10:
                    showAllUsers();
                    break;
                case 11:
                    switchUser();
                    break;
                case 0:
                    saveData();
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // === СОЗДАНИЕ НОВОГО ПОЛЬЗОВАТЕЛЯ ===
    private static void createNewUser() {
        System.out.println("=== Create New User ===");
        System.out.print("Enter name: ");
        String name = scanner.nextLine();
        System.out.print("Enter surname: ");
        String surname = scanner.nextLine();
        System.out.print("Enter login: ");
        String login = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();


        for (Person person : persons) {
            if (person.getlogin().equals(login)) {
                System.out.println("Error: User with this login already exists!");
                return;
            }
        }


        int newId = persons.isEmpty() ? 1 : persons.get(persons.size() - 1).getId() + 1;
        Person newUser = new Person(newId, name, surname, login, password);
        persons.add(newUser);

        System.out.println("User created successfully: " + name + " " + surname);
        System.out.println("Login: " + login + ", Password: " + password);


        System.out.print("Create account for this user? (y/n): ");
        String createAccount = scanner.nextLine().toLowerCase();

        if (createAccount.equals("y") || createAccount.equals("yes")) {

            Person tempUser = currentUser;
            currentUser = newUser;
            createAccount();
            currentUser = tempUser;
        }
    }

    // === СОЗДАТЬ ДРУГОЙ СЧЕТ (для текущего пользователя) ===
    private static void createAccount() {
        System.out.println("=== Create Another Account ===");
        System.out.print("Enter currency (USD/EUR/CNY/GBP/RUB): ");
        String currency = scanner.nextLine().toUpperCase();

        if (!isValidCurrency(currency)) {
            System.out.println("Invalid currency! Using USD as default.");
            currency = "USD";
        }

        System.out.print("Enter initial deposit: ");
        double deposit = scanner.nextDouble();
        scanner.nextLine();

        if (deposit < 0) {
            System.out.println("Error: Initial deposit cannot be negative! Setting to 0.");
            deposit = 0;
        }

        deposit = Double.parseDouble(df.format(deposit));


        BankAccount account = new BankAccount(currentUser, currency, deposit);
        accounts.add(account);
        addToSearchIndexes(account);

        System.out.println("Account created successfully! Account number: " + account.getAccountNumber());
    }

    // === ПОКАЗАТЬ ВСЕХ ПОЛЬЗОВАТЕЛЕЙ ===
    private static void showAllUsers() {
        System.out.println("=== All Users ===");
        if (persons.isEmpty()) {
            System.out.println("No users found.");
            return;
        }

        for (Person person : persons) {
            System.out.println("ID: " + person.getId());
            System.out.println("Name: " + person.getName() + " " + person.getSurname());
            System.out.println("Login: " + person.getlogin());

            // Показываем счета этого пользователя
            int accountCount = 0;
            for (BankAccount account : accounts) {
                if (account.getOwner().getId() == person.getId()) {
                    accountCount++;
                }
            }
            System.out.println("Accounts: " + accountCount);
            System.out.println("-------------------");
        }
    }

    // === ПОКАЗАТЬ ВСЕ СЧЕТА (всех пользователей) ===
    private static void showAllAccounts() {
        System.out.println("=== All Accounts ===");
        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }

        for (BankAccount account : accounts) {
            printAccountInfo(account);
            System.out.println("-------------------");
        }
    }

    // === ПОКАЗАТЬ МОИ СЧЕТА ===
    private static void showMyAccounts() {
        System.out.println("=== My Accounts ===");
        boolean found = false;
        for (BankAccount account : accounts) {
            if (account.getOwner().getId() == currentUser.getId()) {
                printAccountInfo(account);
                System.out.println("-------------------");
                found = true;
            }
        }
        if (!found) {
            System.out.println("No accounts found.");
        }
    }

    private static void printMainMenu() {
        System.out.println("\n=== Bank System ===");
        System.out.println("Logged in as: " + currentUser.getName() + " " + currentUser.getSurname());
        System.out.println("1. Create New User");
        System.out.println("2. Create Another Account");
        System.out.println("3. Search Accounts");
        System.out.println("4. Deposit Money");
        System.out.println("5. Withdraw Money");
        System.out.println("6. Transfer Money");
        System.out.println("7. Show Balance");
        System.out.println("8. Show Transactions");
        System.out.println("9. Show All Accounts");
        System.out.println("10. Show All Users");
        System.out.println("11. Switch User");
        System.out.println("0. Exit");
        System.out.print("Choose option: ");
    }

    // === АУТЕНТИФИКАЦИЯ ===
    private static boolean authenticateUser() {
        if (persons.isEmpty()) {
            System.out.println("No users found. Please create an account first.");
            return createFirstUser();
        }

        System.out.println("=== Bank System Login ===");
        System.out.print("Enter login: ");
        String login = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        for (Person person : persons) {
            if (person.getlogin().equals(login) && person.getPassword().equals(password)) {
                currentUser = person;
                System.out.println("Welcome, " + person.getName() + " " + person.getSurname() + "!");
                return true;
            }
        }

        System.out.println("Invalid login or password!");
        return false;
    }

    // Создание первого пользователя если нет сохраненных
    private static boolean createFirstUser() {
        System.out.println("=== Create First User ===");
        System.out.print("Enter name: ");
        String name = scanner.nextLine();
        System.out.print("Enter surname: ");
        String surname = scanner.nextLine();
        System.out.print("Enter login: ");
        String login = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        // Создаем счет для первого пользователя
        System.out.print("Enter currency for first account (USD/EUR/CNY/GBP/RUB): ");
        String currency = scanner.nextLine().toUpperCase();
        System.out.print("Enter initial deposit: ");
        double deposit = scanner.nextDouble();
        scanner.nextLine();

        if (deposit < 0) {
            System.out.println("Error: Initial deposit cannot be negative! Setting to 0.");
            deposit = 0;
        }

        deposit = Double.parseDouble(df.format(deposit));

        // Создаем Person
        Person person = new Person(1, name, surname, login, password);
        persons.add(person);
        currentUser = person;

        // Создаем BankAccount для первого пользователя
        BankAccount account = new BankAccount(person, currency, deposit);
        accounts.add(account);
        addToSearchIndexes(account);

        System.out.println("User created successfully! Welcome, " + name + " " + surname + "!");
        System.out.println("Your first account created: " + account.getAccountNumber() + " in " + currency);
        return true;
    }

    // Смена пользователя
    private static void switchUser() {
        System.out.println("=== Switch User ===");
        if (authenticateUser()) {
            System.out.println("Switched to user: " + currentUser.getName() + " " + currentUser.getSurname());
        }
    }

    // === ПОИСК ===
    private static void searchAccounts() {
        System.out.println("\n=== Search Your Accounts ===");
        System.out.println("1. Search by Account Number");
        System.out.println("2. Show My Accounts");
        System.out.print("Choose search type: ");

        int choice = scanner.nextInt();
        scanner.nextLine();

        switch (choice) {
            case 1:
                searchByAccountNumber();
                break;
            case 2:
                showMyAccounts();
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }

    private static void searchByAccountNumber() {
        System.out.print("Enter account number: ");
        String accountNumber = scanner.nextLine();

        BankAccount account = accountByNumber.get(accountNumber);
        if (account != null && account.getOwner().getId() == currentUser.getId()) {
            printAccountInfo(account);
        } else {
            System.out.println("Account not found or access denied!");
        }
    }

    // === ОПЕРАЦИИ ===
    private static void depositMoney() {
        BankAccount account = findMyAccountByInput("Enter your account number for deposit: ");
        if (account == null) return;

        System.out.print("Enter amount: ");
        double amount = scanner.nextDouble();
        scanner.nextLine();
        System.out.print("Enter currency: ");
        String currency = scanner.nextLine();

        amount = Double.parseDouble(df.format(amount));
        account.deposit(amount, currency);
        System.out.println("Deposit successful!");
    }

    private static void withdrawMoney() {
        BankAccount account = findMyAccountByInput("Enter your account number for withdrawal: ");
        if (account == null) return;

        System.out.print("Enter amount: ");
        double amount = scanner.nextDouble();
        scanner.nextLine();
        System.out.print("Enter currency: ");
        String currency = scanner.nextLine();

        amount = Double.parseDouble(df.format(amount));
        try {
            account.withdraw(amount, currency);
            System.out.println("Withdrawal successful!");
        } catch (NotEnoughMoneyException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void transferMoney() {
        BankAccount fromAccount = findMyAccountByInput("From your account (enter account number): ");
        if (fromAccount == null) return;

        BankAccount toAccount = findAccountByInput("To account (enter account number): ");
        if (toAccount == null) return;

        if (fromAccount.getAccountNumber().equals(toAccount.getAccountNumber())) {
            System.out.println("Error: Cannot transfer to the same account!");
            return;
        }

        System.out.print("Enter amount: ");
        double amount = scanner.nextDouble();
        scanner.nextLine();
        amount = Double.parseDouble(df.format(amount));

        try {
            fromAccount.transfer(toAccount, amount);
            System.out.println("Transfer successful!");
        } catch (NotEnoughMoneyException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void showBalance() {
        BankAccount account = findMyAccountByInput("Enter your account number for balance: ");
        if (account == null) return;

        System.out.print("Enter currency for balance (or press Enter for account currency): ");
        String currency = scanner.nextLine();
        if (currency.isEmpty()) {
            currency = account.getCurrency();
        }

        double balance = account.getBalance(currency);
        balance = Double.parseDouble(df.format(balance));
        System.out.println("Balance: " + balance + " " + currency);
    }

    private static void showTransactions() {
        BankAccount account = findMyAccountByInput("Enter your account number for transactions: ");
        if (account == null) return;

        account.printTransactions();
    }

    // === ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ===
    private static BankAccount findMyAccountByInput(String message) {
        System.out.print(message);
        String accountNumber = scanner.nextLine();

        BankAccount account = accountByNumber.get(accountNumber);
        if (account == null || account.getOwner().getId() != currentUser.getId()) {
            System.out.println("Account not found or access denied!");
            return null;
        }
        return account;
    }

    private static BankAccount findAccountByInput(String message) {
        System.out.print(message);
        String accountNumber = scanner.nextLine();

        BankAccount account = accountByNumber.get(accountNumber);
        if (account == null) {
            System.out.println("Account not found!");
        }
        return account;
    }

    private static void printAccountInfo(BankAccount account) {
        double roundedBalance = Double.parseDouble(df.format(account.getBalance()));
        System.out.println("Account: " + account.getAccountNumber());
        System.out.println("Owner: " + account.getOwner().getName() + " " + account.getOwner().getSurname());
        System.out.println("Currency: " + account.getCurrency());
        System.out.println("Balance: " + roundedBalance);
    }

    private static void addToSearchIndexes(BankAccount account) {
        accountByNumber.put(account.getAccountNumber(), account);
    }

    private static void rebuildSearchIndexes() {
        accountByNumber.clear();
        for (BankAccount account : accounts) {
            addToSearchIndexes(account);
        }
    }

    private static boolean isValidCurrency(String currency) {
        return currency.equals("USD") || currency.equals("EUR") ||
                currency.equals("CNY") || currency.equals("GBP") ||
                currency.equals("RUB");
    }

    // === ФАЙЛЫ ===
    private static void saveData() {
        savePersons();
        saveAccounts();
        System.out.println("All data saved successfully!");
    }

    private static void loadData() {
        loadPersons();
        loadAccounts();
        rebuildSearchIndexes();
        System.out.println("Data loaded successfully!");
    }

    private static void saveAccounts() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("accounts.txt"))) {
            for (BankAccount account : accounts) {
                writer.println(account.getAccountNumber() + "," +
                        account.getCurrency() + "," +
                        account.getBalance() + "," +
                        account.getOwner().getId());
            }
        } catch (IOException e) {
            System.out.println("Error saving accounts: " + e.getMessage());
        }
    }

    private static void loadAccounts() {
        try (BufferedReader reader = new BufferedReader(new FileReader("accounts.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    String accNum = parts[0];
                    String currency = parts[1];
                    double balance = Double.parseDouble(parts[2]);
                    int ownerId = Integer.parseInt(parts[3]);

                    Person owner = findPersonById(ownerId);
                    if (owner != null) {
                        BankAccount account = new BankAccount(owner, currency, balance);
                        account.setAccountNumber(accNum);
                        accounts.add(account);
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("No saved accounts found.");
        } catch (IOException e) {
            System.out.println("Error loading accounts: " + e.getMessage());
        }
    }

    private static void savePersons() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("persons.txt"))) {
            for (Person person : persons) {
                writer.println(person.getId() + "," +
                        person.getName() + "," +
                        person.getSurname() + "," +
                        person.getlogin() + "," +
                        person.getPassword());
            }
        } catch (IOException e) {
            System.out.println("Error saving persons: " + e.getMessage());
        }
    }

    private static void loadPersons() {
        try (BufferedReader reader = new BufferedReader(new FileReader("persons.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 5) {
                    int id = Integer.parseInt(parts[0]);
                    String name = parts[1];
                    String surname = parts[2];
                    String login = parts[3];
                    String password = parts[4];

                    Person person = new Person(id, name, surname, login, password);
                    persons.add(person);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("No saved persons found.");
        } catch (IOException e) {
            System.out.println("Error loading persons: " + e.getMessage());
        }
    }

    private static Person findPersonById(int id) {
        for (Person person : persons) {
            if (person.getId() == id) {
                return person;
            }
        }
        return null;
    }
}