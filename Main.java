import exception.LimitExceededException;
import model.Account;
import model.Loan;
import model.User;
import report.ReportService;
import service.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;


public class Main {

    static AuthService       auth       = new AuthService();
    static AccountService    accounts   = new AccountService();
    static TransactionService txEngine  = new TransactionService();
    static LoanService       loans      = new LoanService();
    static ReportService     reports    = new ReportService(txEngine, accounts, loans, auth);
    static Scanner           sc         = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║  SECURE FINANCIAL SERVICES MANAGEMENT SYSTEM ║");
        System.out.println("║         Bahria University — BSCS-2A          ║");
        System.out.println("╚══════════════════════════════════════════════╝");

        // Seed demo admin
        auth.register("Admin User", "admin@bank.com", "03001234567",
                "1990-01-01", "42201-1234567-1", "Admin@1234", User.Role.ADMIN);

        while (true) {
            if (!auth.isLoggedIn()) showGuestMenu();
            else showUserMenu();
        }
    }

    static void showGuestMenu() {
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("1. Register   2. Login   3. Reset Password   0. Exit");
        System.out.print("Choice: ");
        String choice = sc.nextLine().trim();
        switch (choice) {
            case "1" -> registerUser();
            case "2" -> loginUser();
            case "3" -> resetPassword();
            case "0" -> { System.out.println("Goodbye!"); System.exit(0); }
            default  -> System.out.println("Invalid choice.");
        }
    }

    static void registerUser() {
        System.out.println("\n--- REGISTER ---");
        System.out.print("Full Name    : "); String name = sc.nextLine();
        System.out.print("Email        : "); String email = sc.nextLine();
        System.out.print("Phone        : "); String phone = sc.nextLine();
        System.out.print("Date of Birth (YYYY-MM-DD): "); String dob = sc.nextLine();
        System.out.print("National ID  : "); String nid = sc.nextLine();
        System.out.print("Password     : "); String pass = sc.nextLine();
        System.out.println(auth.register(name, email, phone, dob, nid, pass, User.Role.CUSTOMER));
    }

    static void loginUser() {
        System.out.println("\n--- LOGIN ---");
        System.out.print("Email   : "); String email = sc.nextLine();
        System.out.print("Password: "); String pass  = sc.nextLine();
        System.out.println(auth.login(email, pass));
    }

    static void resetPassword() {
        System.out.println("\n--- RESET PASSWORD ---");
        System.out.print("Email      : "); String email = sc.nextLine();
        System.out.print("National ID: "); String nid   = sc.nextLine();
        System.out.print("New Password: "); String pass  = sc.nextLine();
        System.out.println(auth.resetPassword(email, nid, pass));
    }

    static void showUserMenu() {
        User u = auth.getCurrentUser();
        System.out.println("\n--- [" + u.getFullName() + " | " + u.getRole() + "] ---");
        System.out.println("1. Account Management");
        System.out.println("2. Transactions");
        System.out.println("3. Loans");
        System.out.println("4. Reports & Statements");
        if (auth.isAdmin()) System.out.println("5. Admin Panel");
        System.out.println("0. Logout");
        System.out.print("Choice: ");
        switch (sc.nextLine().trim()) {
            case "1" -> accountMenu();
            case "2" -> transactionMenu();
            case "3" -> loanMenu();
            case "4" -> reportMenu();
            case "5" -> { if (auth.isAdmin()) adminMenu(); }
            case "0" -> System.out.println(auth.logout());
            default  -> System.out.println("Invalid choice.");
        }
    }

    static void accountMenu() {
        System.out.println("\n--- ACCOUNT MANAGEMENT ---");
        System.out.println("1. Open Account  2. Balance Inquiry  3. My Accounts  4. Close Account");
        System.out.print("Choice: ");
        switch (sc.nextLine().trim()) {
            case "1" -> {
                System.out.println("Type: 1=SAVINGS  2=CURRENT  3=FIXED_DEPOSIT");
                System.out.print("Choice: ");
                String t = sc.nextLine().trim();
                Account.Type type = switch (t) {
                    case "2" -> Account.Type.CURRENT;
                    case "3" -> Account.Type.FIXED_DEPOSIT;
                    default  -> Account.Type.SAVINGS;
                };
                System.out.println(accounts.openAccount(auth.getCurrentUser().getUserId(), type));
            }
            case "2" -> {
                System.out.print("Account Number: "); String acc = sc.nextLine();
                System.out.println(accounts.balanceInquiry(acc));
            }
            case "3" -> {
                List<Account> list = accounts.getAccountsForUser(auth.getCurrentUser().getUserId());
                if (list.isEmpty()) System.out.println("No accounts found.");
                else list.forEach(System.out::println);
            }
            case "4" -> {
                System.out.print("Account Number: "); String acc = sc.nextLine();
                System.out.println(accounts.closeAccount(acc));
            }
        }
    }

    static void transactionMenu() {
        System.out.println("\n--- TRANSACTIONS ---");
        System.out.println("1. Deposit  2. Withdraw  3. Transfer  4. Bill Payment  5. History");
        System.out.print("Choice: ");
        try {
            switch (sc.nextLine().trim()) {
                case "1" -> {
                    System.out.print("Account: "); Account a = getAccount();
                    System.out.print("Amount : "); BigDecimal amt = new BigDecimal(sc.nextLine());
                    System.out.println(txEngine.deposit(a, amt));
                }
                case "2" -> {
                    System.out.print("Account: "); Account a = getAccount();
                    System.out.print("Amount : "); BigDecimal amt = new BigDecimal(sc.nextLine());
                    System.out.println(txEngine.withdraw(a, amt));
                }
                case "3" -> {
                    System.out.print("From Account: "); Account from = getAccount();
                    System.out.print("To Account  : "); Account to   = getAccount();
                    System.out.print("Amount      : "); BigDecimal amt = new BigDecimal(sc.nextLine());
                    System.out.println(txEngine.transfer(from, to, amt));
                }
                case "4" -> {
                    System.out.print("Account    : "); Account a = getAccount();
                    System.out.print("Bill Desc  : "); String desc = sc.nextLine();
                    System.out.print("Amount     : "); BigDecimal amt = new BigDecimal(sc.nextLine());
                    System.out.println(txEngine.payBill(a, amt, desc));
                }
                case "5" -> {
                    System.out.print("Account: "); String accNo = sc.nextLine();
                    List<model.Transaction> hist = txEngine.getHistory(accNo, 10);
                    if (hist.isEmpty()) System.out.println("No transactions.");
                    else hist.forEach(System.out::println);
                }
            }
        } catch (LimitExceededException e) {
            System.out.println("LIMIT EXCEEDED: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("ERROR: Invalid amount.");
        }
    }

    static void loanMenu() {
        System.out.println("\n--- LOANS ---");
        System.out.println("1. Apply  2. View My Loans  3. Pay EMI  4. Repayment Schedule");
        System.out.print("Choice: ");
        switch (sc.nextLine().trim()) {
            case "1" -> {
                System.out.print("Principal (PKR): "); BigDecimal p = new BigDecimal(sc.nextLine());
                System.out.print("Annual Rate (%): "); double r = Double.parseDouble(sc.nextLine());
                System.out.print("Tenure (months): "); int n = Integer.parseInt(sc.nextLine());
                System.out.println(loans.applyLoan(auth.getCurrentUser().getUserId(), p, r, n, accounts));
            }
            case "2" -> {
                List<Loan> list = loans.getLoansForUser(auth.getCurrentUser().getUserId());
                if (list.isEmpty()) System.out.println("No loans.");
                else list.forEach(System.out::println);
            }
            case "3" -> {
                System.out.print("Loan ID       : "); String lid = sc.nextLine();
                System.out.print("From Account  : "); Account a = getAccount();
                System.out.println(loans.payInstallment(lid, a, txEngine));
            }
            case "4" -> {
                System.out.print("Loan ID: "); Loan l = loans.getLoan(sc.nextLine());
                if (l == null) System.out.println("Loan not found.");
                else System.out.println(l.getRepaymentSchedule());
            }
        }
    }

    static void reportMenu() {
        System.out.println("\n--- REPORTS ---");
        System.out.println("1. Mini Statement  2. Full Statement  3. Export Statement  4. Apply Monthly Interest");
        System.out.print("Choice: ");
        switch (sc.nextLine().trim()) {
            case "1" -> {
                System.out.print("Account: "); System.out.println(reports.miniStatement(sc.nextLine()));
            }
            case "2" -> {
                System.out.print("Account   : "); String acc = sc.nextLine();
                System.out.print("From (YYYY-MM-DD): "); LocalDate from = LocalDate.parse(sc.nextLine());
                System.out.print("To   (YYYY-MM-DD): "); LocalDate to   = LocalDate.parse(sc.nextLine());
                System.out.println(reports.fullStatement(acc, from, to));
            }
            case "3" -> {
                System.out.print("Account   : "); String acc = sc.nextLine();
                System.out.print("From (YYYY-MM-DD): "); LocalDate from = LocalDate.parse(sc.nextLine());
                System.out.print("To   (YYYY-MM-DD): "); LocalDate to   = LocalDate.parse(sc.nextLine());
                System.out.println(reports.exportStatement(acc, from, to));
            }
            case "4" -> System.out.println(accounts.applyMonthlyInterest());
        }
    }

    static void adminMenu() {
        System.out.println("\n--- ADMIN PANEL ---");
        System.out.println("1. Dashboard  2. Approve Loan  3. Suspend Account  4. Unlock User  5. Overdue Check");
        System.out.print("Choice: ");
        switch (sc.nextLine().trim()) {
            case "1" -> System.out.println(reports.adminDashboard());
            case "2" -> {
                System.out.print("Loan ID: "); System.out.println(loans.approveLoan(sc.nextLine()));
            }
            case "3" -> {
                System.out.print("Account: "); System.out.println(accounts.suspendAccount(sc.nextLine()));
            }
            case "4" -> {
                System.out.print("Email: "); System.out.println(auth.unlockUser(sc.nextLine()));
            }
            case "5" -> System.out.println(loans.checkOverdueLoans());
        }
    }

    static Account getAccount() {
        String no = sc.nextLine().trim();
        Account a = accounts.getAccount(no);
        if (a == null) {
            System.out.println("ERROR: Account not found.");
            return null;
        }
        return a;
    }
}
