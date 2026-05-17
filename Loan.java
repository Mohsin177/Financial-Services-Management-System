package model;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;

public class Loan {
    public enum Status { PENDING, APPROVED, ACTIVE, CLOSED, DEFAULTED }

    private String loanId;
    private String userId;
    private BigDecimal principal;
    private double annualRatePercent;
    private int tenureMonths;
    private BigDecimal emi;
    private Status status;
    private int creditScore;
    private LocalDate startDate;
    private int paidInstallments;

    public Loan(String loanId, String userId, BigDecimal principal,
                double annualRatePercent, int tenureMonths, int creditScore) {
        this.loanId = loanId;
        this.userId = userId;
        this.principal = principal;
        this.annualRatePercent = annualRatePercent;
        this.tenureMonths = tenureMonths;
        this.creditScore = creditScore;
        this.status = Status.PENDING;
        this.paidInstallments = 0;
        this.emi = calculateEMI(principal, annualRatePercent, tenureMonths);
    }

    /** EMI = P * R * (1+R)^N / ((1+R)^N - 1) */
    public static BigDecimal calculateEMI(BigDecimal P, double annualRate, int N) {
        double R = annualRate / 100.0 / 12.0;
        double power = Math.pow(1 + R, N);
        double emiVal = P.doubleValue() * R * power / (power - 1);
        return new BigDecimal(emiVal).setScale(2, RoundingMode.HALF_UP);
    }

    public void approve() {
        this.status = Status.APPROVED;
        this.startDate = LocalDate.now();
    }

    public void activate() { this.status = Status.ACTIVE; }

    public void payInstallment() {
        paidInstallments++;
        if (paidInstallments >= tenureMonths) status = Status.CLOSED;
    }

    public boolean isOverdue() {
        if (status != Status.ACTIVE || startDate == null) return false;
        long monthsPassed = java.time.temporal.ChronoUnit.MONTHS.between(startDate, LocalDate.now());
        return paidInstallments < monthsPassed;
    }

    public String getLoanId()        { return loanId; }
    public String getUserId()        { return userId; }
    public BigDecimal getPrincipal() { return principal; }
    public double getAnnualRate()    { return annualRatePercent; }
    public int getTenureMonths()     { return tenureMonths; }
    public BigDecimal getEmi()       { return emi; }
    public Status getStatus()        { return status; }
    public int getCreditScore()      { return creditScore; }
    public int getPaidInstallments() { return paidInstallments; }
    public void setStatus(Status s)  { this.status = s; }

    public String getRepaymentSchedule() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-6s %-12s %-12s %-12s\n", "Month", "EMI", "Interest", "Principal"));
        sb.append("-".repeat(44)).append("\n");
        BigDecimal balance = principal;
        double R = annualRatePercent / 100.0 / 12.0;
        for (int i = 1; i <= tenureMonths; i++) {
            BigDecimal interest = balance.multiply(BigDecimal.valueOf(R)).setScale(2, RoundingMode.HALF_UP);
            BigDecimal principalPart = emi.subtract(interest);
            balance = balance.subtract(principalPart).max(BigDecimal.ZERO);
            sb.append(String.format("%-6d PKR %-9.2f PKR %-9.2f PKR %.2f\n",
                    i, emi, interest, principalPart));
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return String.format("Loan[%s | PKR %.2f | %d months | EMI: %.2f | %s | Credit: %d]",
                loanId, principal, tenureMonths, emi, status, creditScore);
    }
}
