package service;

import model.Account;
import model.User;

import java.math.BigDecimal;
import java.util.*;

/**
 * Module 2 — Account Management
 */
public class AccountService {

    private Map<String, Account> accounts = new HashMap<>();
    private Map<String, List<Account>> userAccounts = new HashMap<>();
    private long accountCounter = 1000000000L;

    /** Open a new account */
    public String openAccount(String ownerId, Account.Type type) {
        String accNo = String.valueOf(++accountCounter);
        Account account = new Account(accNo, ownerId, type);
        accounts.put(accNo, account);
        userAccounts.computeIfAbsent(ownerId, k -> new ArrayList<>()).add(account);
        return "SUCCESS: Account opened. Number = " + accNo;
    }

    /** Get account by number */
    public Account getAccount(String accountNumber) {
        return accounts.get(accountNumber);
    }

    /** Get all accounts for a user */
    public List<Account> getAccountsForUser(String userId) {
        return userAccounts.getOrDefault(userId, new ArrayList<>());
    }

    /** Balance inquiry */
    public String balanceInquiry(String accountNumber) {
        Account acc = accounts.get(accountNumber);
        if (acc == null) return "ERROR: Account not found.";
        return String.format("Balance for %s: PKR %.2f [%s]",
                accountNumber, acc.getBalance(), acc.getStatus());
    }

    /** Suspend account (ADMIN/TELLER only) */
    public String suspendAccount(String accountNumber) {
        Account acc = accounts.get(accountNumber);
        if (acc == null) return "ERROR: Account not found.";
        acc.setStatus(Account.Status.SUSPENDED);
        return "Account " + accountNumber + " suspended.";
    }

    /** Close account */
    public String closeAccount(String accountNumber) {
        Account acc = accounts.get(accountNumber);
        if (acc == null) return "ERROR: Account not found.";
        if (acc.getBalance().compareTo(BigDecimal.ZERO) > 0)
            return "ERROR: Cannot close account with positive balance.";
        acc.setStatus(Account.Status.CLOSED);
        return "Account " + accountNumber + " closed.";
    }

    /** Apply monthly interest to all active accounts */
    public String applyMonthlyInterest() {
        int count = 0;
        for (Account acc : accounts.values()) {
            if (acc.getStatus() == Account.Status.ACTIVE) {
                acc.applyMonthlyInterest();
                count++;
            }
        }
        return "Monthly interest applied to " + count + " account(s).";
    }

    public Collection<Account> getAllAccounts() { return accounts.values(); }
}
