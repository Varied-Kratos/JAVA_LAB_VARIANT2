import java.io.Serializable;
import java.time.LocalDateTime;

public class Transaction implements Serializable {
    private LocalDateTime date;
    private String type;
    private double amount;
    private String currency;
    private String details;

    public Transaction() {
        date = LocalDateTime.now();
        type = "UNKNOWN";
        amount = 0.0;
        currency = "RUB";
        details = "No details";
    }

    public Transaction(double amount, String currency, String details, String type){
        date = LocalDateTime.now();
        this.amount = amount;
        this.currency = currency;
        this.details = details;
        this.type = type;
    }

    @Override
    public String toString(){
        String action = "";
        switch (type) {
            case "DEPOSIT":
                action = "was deposited";
                break;
            case "WITHDRAWAL":
                action = "was withdrawn";
                break;
            case "TRANSFER_OUT":
                action = "was transferred out";
                break;
            case "TRANSFER_IN":
                action = "was transferred in";
                break;
            case "OPENING":
                action = "account opened with";
                break;
            default:
                action = "was processed";
        }

        return "Time: " + date +
                "\n" + amount + " " + currency + " " + action +
                "\nDetails: " + details;
    }
}