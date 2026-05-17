package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {
    public enum Type { DEPOSIT, WITHDRAWAL, TRANSFER, BILL_PAYMENT }

    private String transactionId;
    private String accountNumber;
    private Type type;
    private BigDecimal amount;
    private String description;
    private LocalDateTime timestamp;
    private BigDecimal balanceAfter;

    public Transaction(String accountNumber, Type type, BigDecimal amount,
                       String description, BigDecimal balanceAfter) {
        this.transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.timestamp = LocalDateTime.now();
        this.balanceAfter = balanceAfter;
    }

    public String getTransactionId()  { return transactionId; }
    public String getAccountNumber()  { return accountNumber; }
    public Type getType()             { return type; }
    public BigDecimal getAmount()     { return amount; }
    public String getDescription()    { return description; }
    public LocalDateTime getTimestamp(){ return timestamp; }
    public BigDecimal getBalanceAfter(){ return balanceAfter; }

    public String toReceipt() {
        return String.format(
            "===== TRANSACTION RECEIPT =====\n" +
            "ID          : %s\n" +
            "Account     : %s\n" +
            "Type        : %s\n" +
            "Amount      : PKR %.2f\n" +
            "Description : %s\n" +
            "Balance     : PKR %.2f\n" +
            "Timestamp   : %s\n" +
            "================================",
            transactionId, accountNumber, type, amount,
            description, balanceAfter, timestamp);
    }

    @Override
    public String toString() {
        return String.format("[%s] %-12s | %-15s | PKR %10.2f | Bal: %.2f",
                timestamp.toLocalDate(), transactionId, type, amount, balanceAfter);
    }
}
