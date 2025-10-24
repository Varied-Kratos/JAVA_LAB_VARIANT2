import java.io.Serializable;
import java.util.ArrayList;

public class BankAccount implements Currencies, CurConverter, BankOperations, Serializable {
    private Person owner;
    private String accountNumber;
    private String currency;
    private double balance;
    private ArrayList<Transaction> transactions;
    private static int nextId = 0;

    public BankAccount() {
        this.owner = null;
        this.accountNumber = "ACC" + nextId++;
        this.currency = "USD";
        this.balance = 0.0;
        this.transactions = new ArrayList<>();

    }

    public BankAccount(Person owner, String currency, double balance){
        this.owner = owner;
        this.currency = currency;
        this.balance = balance;
        this.transactions = new ArrayList<>();
        this.accountNumber = "ACC" + nextId;

        // ИСПРАВЛЕНО: правильный тип транзакции
        Transaction openingTransaction = new Transaction(
                balance,
                currency,
                "Account opening deposit",
                "OPENING"  // было "DEPOSIT"
        );
        transactions.add(openingTransaction);
        nextId++;
    }

    public Person getOwner() {
        return owner;
    }

    public void setOwner(Person owner) {
        this.owner = owner;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public ArrayList<Transaction> getTransactions() {
        return transactions;
    }

    public void setTransactions(ArrayList<Transaction> transactions) {
        this.transactions = transactions;
    }

    public static int getNextId() {
        return nextId;
    }

    public static void setNextId(int nextId) {
        BankAccount.nextId = nextId;
    }


    // Реализация интерфейса CurConverter
    @Override
    public void rub_to_cur(String cur) throws UnknownCurrency {
        this.currency = cur;

        switch (cur){
            case "USD" : {
                this.balance /= USD;
                break;
            }
            case "EUR" : {
                this.balance /= EUR;
                break;
            }
            case "CNY" : {
                this.balance /= CNY;
                break;
            }
            case "GBP" : {
                this.balance /= GBP;
            }
            default:
                throw new UnknownCurrency("Unknown currency");

        }


    }
    @Override
    public void cur_to_rub(String cur) throws UnknownCurrency{
        this.currency = cur;

        switch (cur){
            case "USD" : {
                this.balance *= USD;
                break;
            }
            case "EUR" : {
                this.balance *= EUR;
                break;
            }
            case "CNY" : {
                this.balance *= CNY;
                break;
            }
            case "GBP" : {
                this.balance *= GBP;
                break;
            }
            default:
                throw new UnknownCurrency("Unknown currency");
        }
    }

    private double convertToRub(String cur, double money) throws UnknownCurrency{

        if(cur.equals("RUB")) return money;
        double res = money;
        switch (cur){
            case "USD" : {
                res *= USD;
                return res;

            }
            case "EUR" : {
                res *= EUR;
                return res;
            }
            case "CNY" : {
                res *= CNY;
                return res;
            }
            case "GBP" : {
                res *= GBP;
                return res;
            }
            default:
                throw new UnknownCurrency("Unknown currency");
        }

    }

    private double convertToCur(String cur, double money) throws UnknownCurrency{
        if(cur.equals("RUB")) return money;
        double res = money;
        switch (cur){
            case "USD" : {
                res /= USD;
                return res;

            }
            case "EUR" : {
                res /= EUR;
                return res;
            }
            case "CNY" : {
                res /= CNY;
                return res;
            }
            case "GBP" : {
                res /= GBP;
                return res;
            }
            default:
                throw new UnknownCurrency("Unknown currency");
        }

    }

    //Реализация интерфейса BankOperations
    @Override
    public void deposit(double amount, String currency) {
        if (this.currency.equals(currency)) {
            this.balance += amount;
        } else {
            try {
                double amountInRub = convertToRub(currency, amount);
                double amountInAccountCurrency = convertToCur(this.currency, amountInRub);
                this.balance += amountInAccountCurrency;
            } catch (UnknownCurrency e) {
                System.out.println("Unknown Currency");
            }
        }
        Transaction tr = new Transaction(amount, currency, "Deposit to account", "DEPOSIT");
        this.transactions.add(tr);
    }

    @Override
    public void withdraw(double amount, String currency) throws NotEnoughMoneyException {
        if (this.currency.equals(currency)) {

            if (this.balance < amount) {
                throw new NotEnoughMoneyException("Not enough money");
            }
            this.balance -= amount;
        } else {
            try {
                double amountInRub = convertToRub(currency, amount);
                double amountInAccountCurrency = convertToCur(this.currency, amountInRub);

                if (this.balance < amountInAccountCurrency) {  // ← Сравниваем сконвертированную сумму
                    throw new NotEnoughMoneyException("Not enough money");
                }
                this.balance -= amountInAccountCurrency;
            } catch (UnknownCurrency e) {
                System.out.println("Unknown Currency");
            }
        }
        Transaction tr = new Transaction(amount, currency, "Withdrawal from account", "WITHDRAWAL");
        this.transactions.add(tr);
    }

    @Override
    public double getBalance(String currency){
        if(this.currency.equals(currency)){
            return this.balance;
        }else{
            if(currency.equals("RUB")){
                try{
                    double money = convertToRub(this.currency, this.balance);
                    return money;
                }catch (UnknownCurrency e){
                    System.out.println(e.getMessage());
                    return 0.0;
                }


            }else{
                try{
                    double money = convertToCur(this.currency, this.balance);
                    return money;
                } catch (UnknownCurrency e){
                    System.out.println(e.getMessage());
                    return 0.0;
                }
            }

        }
    }

    @Override
    public void printTransactions(){
        System.out.println("Transaction history for account: " + accountNumber);
        System.out.println("==============================================");

        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
        } else {
            for (Transaction transaction : transactions) {
                System.out.println(transaction.toString());
                System.out.println("----------------------------------------------");
            }
        }
    }

    @Override
    public void transfer(BankAccount toAccount, double amount) throws NotEnoughMoneyException {
        if(this.balance < amount){
            throw new NotEnoughMoneyException("Not enough money");
        } else {
            String targetCurrency = toAccount.getCurrency();
            if(this.currency.equals(targetCurrency)){
                // Валюты совпадают - простой перевод
                this.balance -= amount;
                toAccount.setBalance(toAccount.getBalance() + amount);
            } else {
                // Разные валюты - конвертация через RUB
                try {
                    // Конвертируем: исходная валюта -> RUB -> целевая валюта
                    double amountInRub = convertToRub(this.currency, amount);
                    double amountInTarget = convertToCur(targetCurrency, amountInRub);

                    this.balance -= amount;
                    toAccount.setBalance(toAccount.getBalance() + amountInTarget);

                } catch (UnknownCurrency e){
                    System.out.println("Transfer failed: Unknown Currency");
                    throw new NotEnoughMoneyException("Currency conversion failed");
                }
            }
        }

        // Транзакции
        Transaction transferOut = new Transaction(amount, this.currency,
                "Transfer to " + toAccount.getAccountNumber(), "TRANSFER_OUT");
        this.transactions.add(transferOut);

        Transaction transferIn = new Transaction(amount, toAccount.getCurrency(),
                "Transfer from " + this.accountNumber, "TRANSFER_IN");
        toAccount.getTransactions().add(transferIn);
    }


}


