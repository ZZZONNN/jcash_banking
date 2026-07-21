package jcash.model;

public class Transaction {
    private long transactionId;
    private long userId;
    private String type;
    private double amount;
    private String details;
    private String dateTime;

    public Transaction() {}

    public Transaction(long userId, String type, double amount, String details) {
        this.userId = userId;
        this.type = type;
        this.amount = amount;
        this.details = details;
    }

    public long getTransactionId() { return transactionId; }
    public long getUserId() { return userId; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public String getDetails() { return details; }
    public String getDateTime() { return dateTime; }

    public void setTransactionId(long transactionId) { this.transactionId = transactionId; }
    public void setUserId(long userId) { this.userId = userId; }
    public void setType(String type) { this.type = type; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setDetails(String details) { this.details = details; }
    public void setDateTime(String dateTime) { this.dateTime = dateTime; }
}
