public interface BankOperations {
    void deposit(double amount, String currency);
    void withdraw(double amount, String currency) throws NotEnoughMoneyException;
    double getBalance(String currency);
    void printTransactions();
    void transfer(BankAccount toAccount, double amount) throws  NotEnoughMoneyException;
}
