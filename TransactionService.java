package service;

import exception.LimitExceededException;
import model.Account;
import model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Module 3 — Transaction Engine
 */
public class TransactionService {

    private Map<String, List<Transaction>> transactionHistory = new HashMap<>();
    private Map<String, BigDecimal> dailyWithdrawals = new HashMap<>();  // accNo+date -> total
    private static final BigDecimal DAILY_WITHDRAWAL_LIMIT = new BigDecimal("100000");

    /** Cash Deposit */
    public String deposit(Account account, BigDecimal amount) {
        if (account.getStatus() != Account.Status.ACTIVE)
            return "ERROR: Account is not active.";
        if (amount.compareTo(BigDecimal.ZERO) <= 0)
            return "ERROR: Amount must be positive.";

        account.deposit(amount);
        Transaction tx = new Transaction(account.getAccountNumber(),
                Transaction.Type.DEPOSIT, amount, "Cash Deposit", account.getBalance());
        recordTransaction(tx);
        return tx.toReceipt();
    }

    /** Cash Withdrawal */
    public String withdraw(Account account, BigDecimal amount) throws LimitExceededException {
        if (account.getStatus() != Account.Status.ACTIVE)
            return "ERROR: Account is not active.";
        if (amount.compareTo(BigDecimal.ZERO) <= 0)
            return "ERROR: Amount must be positive.";
        if (account.getBalance().compareTo(amount) < 0)
            return "ERROR: Insufficient funds.";

        String dailyKey = account.getAccountNumber() + ":" + LocalDate.now();
        BigDecimal todayTotal = dailyWithdrawals.getOrDefault(dailyKey, BigDecimal.ZERO).add(amount);
        if (todayTotal.compareTo(DAILY_WITHDRAWAL_LIMIT) > 0)
            throw new LimitExceededException("Daily withdrawal limit (PKR 100,000) exceeded.");

        account.withdraw(amount);
        dailyWithdrawals.put(dailyKey, todayTotal);
        Transaction tx = new Transaction(account.getAccountNumber(),
                Transaction.Type.WITHDRAWAL, amount, "Cash Withdrawal", account.getBalance());
        recordTransaction(tx);
        return tx.toReceipt();
    }

    /** Fund Transfer — atomic debit/credit */
    public String transfer(Account from, Account to, BigDecimal amount) throws LimitExceededException {
        if (from.getStatus() != Account.Status.ACTIVE)
            return "ERROR: Source account is not active.";
        if (to.getStatus() != Account.Status.ACTIVE)
            return "ERROR: Destination account is not active.";
        if (amount.compareTo(BigDecimal.ZERO) <= 0)
            return "ERROR: Amount must be positive.";
        if (from.getBalance().compareTo(amount) < 0)
            return "ERROR: Insufficient funds.";

        String dailyKey = from.getAccountNumber() + ":" + LocalDate.now();
        BigDecimal todayTotal = dailyWithdrawals.getOrDefault(dailyKey, BigDecimal.ZERO).add(amount);
        if (todayTotal.compareTo(DAILY_WITHDRAWAL_LIMIT) > 0)
            throw new LimitExceededException("Daily limit exceeded for transfers.");

        // Atomic operation
        from.withdraw(amount);
        to.deposit(amount);
        dailyWithdrawals.put(dailyKey, todayTotal);

        Transaction debit = new Transaction(from.getAccountNumber(), Transaction.Type.TRANSFER,
                amount, "Transfer to " + to.getAccountNumber(), from.getBalance());
        Transaction credit = new Transaction(to.getAccountNumber(), Transaction.Type.TRANSFER,
                amount, "Transfer from " + from.getAccountNumber(), to.getBalance());
        recordTransaction(debit);
        recordTransaction(credit);

        return "Transfer successful.\n" + debit.toReceipt();
    }

    /** Bill Payment */
    public String payBill(Account account, BigDecimal amount, String billDescription) throws LimitExceededException {
        if (account.getStatus() != Account.Status.ACTIVE)
            return "ERROR: Account is not active.";
        if (account.getBalance().compareTo(amount) < 0)
            return "ERROR: Insufficient funds.";

        String dailyKey = account.getAccountNumber() + ":" + LocalDate.now();
        BigDecimal todayTotal = dailyWithdrawals.getOrDefault(dailyKey, BigDecimal.ZERO).add(amount);
        if (todayTotal.compareTo(DAILY_WITHDRAWAL_LIMIT) > 0)
            throw new LimitExceededException("Daily limit exceeded.");

        account.withdraw(amount);
        dailyWithdrawals.put(dailyKey, todayTotal);
        Transaction tx = new Transaction(account.getAccountNumber(),
                Transaction.Type.BILL_PAYMENT, amount, "Bill: " + billDescription, account.getBalance());
        recordTransaction(tx);
        return tx.toReceipt();
    }

    /** Get last N transactions */
    public List<Transaction> getHistory(String accountNumber, int limit) {
        List<Transaction> list = transactionHistory.getOrDefault(accountNumber, new ArrayList<>());
        return list.subList(Math.max(0, list.size() - limit), list.size());
    }

    /** Search transactions by date range */
    public List<Transaction> getHistoryByDateRange(String accountNumber, LocalDate from, LocalDate to) {
        return transactionHistory.getOrDefault(accountNumber, new ArrayList<>()).stream()
                .filter(tx -> {
                    LocalDate d = tx.getTimestamp().toLocalDate();
                    return !d.isBefore(from) && !d.isAfter(to);
                })
                .sorted(Comparator.comparing(Transaction::getTimestamp))
                .collect(Collectors.toList());
    }

    private void recordTransaction(Transaction tx) {
        transactionHistory.computeIfAbsent(tx.getAccountNumber(), k -> new ArrayList<>()).add(tx);
    }

    public Map<String, List<Transaction>> getAllTransactions() { return transactionHistory; }
}
