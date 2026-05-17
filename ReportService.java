package report;

import model.Account;
import model.Loan;
import model.Transaction;
import model.User;
import security.SecurityUtils;
import service.AccountService;
import service.AuthService;
import service.LoanService;
import service.TransactionService;

import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

/**
 * Module 6 — Reporting & Statements
 */
public class ReportService {

    private TransactionService txService;
    private AccountService accountService;
    private LoanService loanService;
    private AuthService authService;

    public ReportService(TransactionService txService, AccountService accountService,
                         LoanService loanService, AuthService authService) {
        this.txService = txService;
        this.accountService = accountService;
        this.loanService = loanService;
        this.authService = authService;
    }

    /** Mini Statement — last 5 transactions */
    public String miniStatement(String accountNumber) {
        Account acc = accountService.getAccount(accountNumber);
        if (acc == null) return "ERROR: Account not found.";

        List<Transaction> txns = txService.getHistory(accountNumber, 5);
        StringBuilder sb = new StringBuilder();
        sb.append("====== MINI STATEMENT ======\n");
        sb.append("Account : ").append(SecurityUtils.maskAccountNumber(accountNumber)).append("\n");
        sb.append("Balance : PKR ").append(String.format("%.2f", acc.getBalance())).append("\n");
        sb.append("----------------------------\n");
        if (txns.isEmpty()) {
            sb.append("No transactions found.\n");
        } else {
            for (Transaction tx : txns) sb.append(tx).append("\n");
        }
        sb.append("============================");
        return sb.toString();
    }

    /** Full Account Statement — date range filtered */
    public String fullStatement(String accountNumber, LocalDate from, LocalDate to) {
        Account acc = accountService.getAccount(accountNumber);
        if (acc == null) return "ERROR: Account not found.";

        List<Transaction> txns = txService.getHistoryByDateRange(accountNumber, from, to);
        StringBuilder sb = new StringBuilder();
        sb.append("======= ACCOUNT STATEMENT =======\n");
        sb.append(String.format("Account : %s\n", SecurityUtils.maskAccountNumber(accountNumber)));
        sb.append(String.format("Period  : %s to %s\n", from, to));
        sb.append("-".repeat(70)).append("\n");
        if (txns.isEmpty()) {
            sb.append("No transactions in this period.\n");
        } else {
            for (Transaction tx : txns) sb.append(tx).append("\n");
        }
        sb.append("=================================");
        return sb.toString();
    }

    /** Export statement to a .txt file (simulating PDF export) */
    public String exportStatement(String accountNumber, LocalDate from, LocalDate to) {
        String content = fullStatement(accountNumber, from, to);
        String filename = "Statement_" + accountNumber + "_" + from + "_to_" + to + ".txt";
        try (FileWriter fw = new FileWriter(filename)) {
            fw.write(content);
            return "Statement exported to: " + filename;
        } catch (IOException e) {
            return "ERROR: Failed to export statement. " + e.getMessage();
        }
    }

    /** Admin Dashboard Summary */
    public String adminDashboard() {
        Collection<Account> allAccounts = accountService.getAllAccounts();
        Collection<Loan> allLoans = loanService.getAllLoans();
        Collection<User> allUsers = authService.getAllUsers();

        long totalAccounts = allAccounts.size();
        BigDecimal totalDeposits = allAccounts.stream()
                .map(Account::getBalance).reduce(BigDecimal.ZERO, BigDecimal::add);
        long activeLoans = allLoans.stream()
                .filter(l -> l.getStatus() == Loan.Status.ACTIVE).count();
        BigDecimal outstandingLoanAmount = allLoans.stream()
                .filter(l -> l.getStatus() == Loan.Status.ACTIVE)
                .map(Loan::getPrincipal).reduce(BigDecimal.ZERO, BigDecimal::add);
        long flaggedAccounts = allAccounts.stream()
                .filter(a -> a.getStatus() == Account.Status.SUSPENDED).count();
        long defaultedLoans = allLoans.stream()
                .filter(l -> l.getStatus() == Loan.Status.DEFAULTED).count();

        return String.format(
            "========= ADMIN DASHBOARD =========\n" +
            "Total Users        : %d\n" +
            "Total Accounts     : %d\n" +
            "Total Deposits     : PKR %.2f\n" +
            "Active Loans       : %d\n" +
            "Outstanding Loans  : PKR %.2f\n" +
            "Flagged Accounts   : %d\n" +
            "Defaulted Loans    : %d\n" +
            "====================================",
            allUsers.size(), totalAccounts, totalDeposits,
            activeLoans, outstandingLoanAmount, flaggedAccounts, defaultedLoans);
    }
}
