package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Account {
    public enum Type   { SAVINGS, CURRENT, FIXED_DEPOSIT }
    public enum Status { ACTIVE, SUSPENDED, CLOSED }

    private String accountNumber;
    private String ownerId;
    private Type type;
    private Status status;
    private BigDecimal balance;
    private LocalDate openedDate;

    // Interest rates per annum
    private static final BigDecimal SAVINGS_RATE       = new BigDecimal("0.05");
    private static final BigDecimal CURRENT_RATE       = new BigDecimal("0.02");
    private static final BigDecimal FIXED_DEPOSIT_RATE = new BigDecimal("0.08");

    public Account(String accountNumber, String ownerId, Type type) {
        this.accountNumber = accountNumber;
        this.ownerId = ownerId;
        this.type = type;
        this.status = Status.ACTIVE;
        this.balance = BigDecimal.ZERO;
        this.openedDate = LocalDate.now();
    }

    public String getAccountNumber() { return accountNumber; }
    public String getOwnerId()       { return ownerId; }
    public Type getType()            { return type; }
    public Status getStatus()        { return status; }
    public BigDecimal getBalance()   { return balance; }
    public LocalDate getOpenedDate() { return openedDate; }

    public void setStatus(Status s)       { this.status = s; }
    public void setBalance(BigDecimal b)  { this.balance = b; }

    public void deposit(BigDecimal amount) {
        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        balance = balance.subtract(amount);
    }

    /** Apply one month of compound interest */
    public void applyMonthlyInterest() {
        BigDecimal rate = getAnnualRate().divide(new BigDecimal("12"), 10, java.math.RoundingMode.HALF_UP);
        BigDecimal interest = balance.multiply(rate);
        balance = balance.add(interest).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    public BigDecimal getAnnualRate() {
        return switch (type) {
            case SAVINGS       -> SAVINGS_RATE;
            case CURRENT       -> CURRENT_RATE;
            case FIXED_DEPOSIT -> FIXED_DEPOSIT_RATE;
        };
    }

    @Override
    public String toString() {
        return String.format("Account[%s | %s | %s | Balance: PKR %.2f]",
                accountNumber, type, status, balance);
    }
}
