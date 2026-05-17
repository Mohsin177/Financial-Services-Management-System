package service;

import model.Loan;

import java.math.BigDecimal;
import java.util.*;

/**
 * Module 4 — Loan & Credit Services
 */
public class LoanService {

    private Map<String, Loan> loans = new HashMap<>();
    private Map<String, List<Loan>> userLoans = new HashMap<>();
    private int loanCounter = 100;

    /** Calculate credit score based on simple heuristics */
    public int calculateCreditScore(String userId, AccountService accountService) {
        int score = 500; // base
        List<model.Account> accs = accountService.getAccountsForUser(userId);
        for (model.Account a : accs) {
            if (a.getBalance().compareTo(new BigDecimal("50000")) >= 0) score += 50;
            if (a.getType() == model.Account.Type.SAVINGS) score += 30;
        }
        // Penalize existing active loans
        List<Loan> existing = userLoans.getOrDefault(userId, new ArrayList<>());
        for (Loan l : existing) {
            if (l.getStatus() == Loan.Status.ACTIVE) score -= 40;
            if (l.getStatus() == Loan.Status.DEFAULTED) score -= 150;
        }
        return Math.min(850, Math.max(300, score));
    }

    /** Apply for a loan */
    public String applyLoan(String userId, BigDecimal principal,
                            double annualRate, int tenureMonths, AccountService accountService) {
        if (principal.compareTo(new BigDecimal("10000")) < 0)
            return "ERROR: Minimum loan amount is PKR 10,000.";
        if (tenureMonths < 6 || tenureMonths > 360)
            return "ERROR: Tenure must be 6–360 months.";

        int creditScore = calculateCreditScore(userId, accountService);
        if (creditScore < 400)
            return "ERROR: Credit score too low (" + creditScore + "). Minimum required: 400.";

        String loanId = "LOAN-" + (++loanCounter);
        Loan loan = new Loan(loanId, userId, principal, annualRate, tenureMonths, creditScore);
        loans.put(loanId, loan);
        userLoans.computeIfAbsent(userId, k -> new ArrayList<>()).add(loan);

        return "Loan application submitted.\n" + loan + "\nEMI: PKR " + loan.getEmi()
                + "\nCredit Score: " + creditScore;
    }

    /** Approve loan (ADMIN/TELLER) */
    public String approveLoan(String loanId) {
        Loan loan = loans.get(loanId);
        if (loan == null) return "ERROR: Loan not found.";
        if (loan.getStatus() != Loan.Status.PENDING) return "ERROR: Loan is not pending.";
        loan.approve();
        loan.activate();
        return "Loan " + loanId + " approved and activated.";
    }

    /** Pay one EMI installment */
    public String payInstallment(String loanId, model.Account fromAccount,
                                  TransactionService txService) {
        Loan loan = loans.get(loanId);
        if (loan == null) return "ERROR: Loan not found.";
        if (loan.getStatus() != Loan.Status.ACTIVE) return "ERROR: Loan is not active.";
        if (fromAccount.getBalance().compareTo(loan.getEmi()) < 0)
            return "ERROR: Insufficient funds to pay EMI of PKR " + loan.getEmi();

        fromAccount.withdraw(loan.getEmi());
        loan.payInstallment();

        String status = loan.getStatus() == Loan.Status.CLOSED
                ? " — Loan FULLY REPAID!" : " — Installment " + loan.getPaidInstallments() + "/" + loan.getTenureMonths();
        return "EMI of PKR " + loan.getEmi() + " paid." + status;
    }

    /** Check for overdue loans */
    public String checkOverdueLoans() {
        StringBuilder sb = new StringBuilder("=== Overdue Loans ===\n");
        boolean found = false;
        for (Loan loan : loans.values()) {
            if (loan.isOverdue()) {
                loan.setStatus(Loan.Status.DEFAULTED);
                sb.append("OVERDUE -> ").append(loan).append("\n");
                found = true;
            }
        }
        return found ? sb.toString() : "No overdue loans.";
    }

    public Loan getLoan(String loanId) { return loans.get(loanId); }
    public List<Loan> getLoansForUser(String userId) {
        return userLoans.getOrDefault(userId, new ArrayList<>());
    }
    public Collection<Loan> getAllLoans() { return loans.values(); }
}
