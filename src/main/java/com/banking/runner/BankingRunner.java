package com.banking.runner;

import com.banking.exception.BankingException;
import com.banking.model.Account;
import com.banking.model.AccountType;
import com.banking.model.Transaction;
import com.banking.service.BankService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

@Component
public class BankingRunner implements CommandLineRunner {

    private final BankService bankService;
    private final Scanner scanner = new Scanner(System.in);

    public BankingRunner(BankService bankService) {
        this.bankService = bankService;
    }

    @Override
    public void run(String... args) {
        printHeader("SPRING BANKING SYSTEM");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice");

            switch (choice) {
                case 1  -> createAccount();
                case 2  -> deposit();
                case 3  -> withdraw();
                case 4  -> transfer();
                case 5  -> checkBalance();
                case 6  -> transactionHistory();
                case 7  -> viewAllAccounts();
                case 8  -> freezeAccount();
                case 9  -> unfreezeAccount();
                case 10 -> deleteAccount();
                case 0  -> { printHeader("Thank you for banking with us!"); running = false; }
                default -> error("Invalid choice. Please try again.");
            }
        }
    }

    // ── Menu ───────────────────────────────────────────────────────────────────

    private void printMenu() {
        System.out.println("\n============================================================");
        System.out.println("                     MAIN MENU");
        System.out.println("============================================================");
        System.out.println("  1.  Create Account");
        System.out.println("  2.  Deposit");
        System.out.println("  3.  Withdraw");
        System.out.println("  4.  Transfer");
        System.out.println("  5.  Check Balance");
        System.out.println("  6.  Transaction History");
        System.out.println("  7.  View All Accounts");
        System.out.println("  8.  Freeze Account");
        System.out.println("  9.  Unfreeze Account");
        System.out.println("  10. Delete Account");
        System.out.println("  0.  Exit");
        System.out.println("============================================================");
    }

    // ── Operations ─────────────────────────────────────────────────────────────

    private void createAccount() {
        printSection("CREATE ACCOUNT");
        String name   = readString("Enter account holder name");
        System.out.println("  Account Types: 1. SAVINGS   2. CURRENT");
        int typeChoice   = readInt("Select account type");
        AccountType type = (typeChoice == 2) ? AccountType.CURRENT : AccountType.SAVINGS;
        double deposit   = readDouble("Enter initial deposit amount (Rs.)");
        String pin       = readString("Set 4-digit PIN");

        try {
            Account account = bankService.createAccount(name, type, deposit, pin);
            success("Account created successfully!");
            System.out.println("  Account Number : " + account.getAccountNumber());
            System.out.println("  Name           : " + account.getOwnerName());
            System.out.println("  Type           : " + account.getAccountType());
            System.out.printf ("  Balance        : Rs.%.2f%n", account.getBalance());
        } catch (BankingException e) {
            error(e.getMessage());
        }
    }

    private void deposit() {
        printSection("DEPOSIT");
        String accNo  = readString("Enter account number");
        double amount = readDouble("Enter deposit amount (Rs.)");

        try {
            Account account = bankService.deposit(accNo, amount);
            success(String.format("Rs.%.2f deposited successfully!", amount));
            System.out.printf("  New Balance : Rs.%.2f%n", account.getBalance());
        } catch (BankingException e) {
            error(e.getMessage());
        }
    }

    private void withdraw() {
        printSection("WITHDRAWAL");
        String accNo  = readString("Enter account number");
        double amount = readDouble("Enter withdrawal amount (Rs.)");

        try {
            Account account = bankService.withdraw(accNo, amount);
            success(String.format("Rs.%.2f withdrawn successfully!", amount));
            System.out.printf("  New Balance : Rs.%.2f%n", account.getBalance());
        } catch (BankingException e) {
            error(e.getMessage());
        }
    }

    private void transfer() {
        printSection("FUND TRANSFER");
        String fromAcc = readString("Enter your account number");
        String toAcc   = readString("Enter recipient account number");
        double amount  = readDouble("Enter transfer amount (Rs.)");

        try {
            bankService.transfer(fromAcc, toAcc, amount);
            success(String.format("Rs.%.2f transferred to %s successfully!", amount, toAcc));
            Account from = bankService.getOrThrow(fromAcc);
            System.out.printf("  Your New Balance : Rs.%.2f%n", from.getBalance());
        } catch (BankingException e) {
            error(e.getMessage());
        }
    }

    private void checkBalance() {
        printSection("BALANCE ENQUIRY");
        String accNo = readString("Enter account number");

        try {
            Account account = bankService.getOrThrow(accNo);
            System.out.println("  Account Number : " + account.getAccountNumber());
            System.out.println("  Name           : " + account.getOwnerName());
            System.out.println("  Type           : " + account.getAccountType());
            System.out.printf ("  Balance        : Rs.%.2f%n", account.getBalance());
            System.out.println("  Status         : " + (account.isFrozen() ? "FROZEN" : "Active"));
        } catch (BankingException e) {
            error(e.getMessage());
        }
    }

    private void transactionHistory() {
        printSection("TRANSACTION HISTORY");
        String accNo = readString("Enter account number");

        try {
            List<Transaction> txns = bankService.getTransactions(accNo);
            if (txns.isEmpty()) {
                info("No transactions found for this account.");
            } else {
                System.out.println();
                txns.forEach(System.out::println);
            }
        } catch (BankingException e) {
            error(e.getMessage());
        }
    }

    private void viewAllAccounts() {
        printSection("ALL ACCOUNTS");
        List<Account> accounts = bankService.getAllAccounts();
        if (accounts.isEmpty()) {
            info("No accounts found.");
            return;
        }
        System.out.printf("%n  %-12s %-20s %-10s %14s %10s%n",
            "Account No", "Name", "Type", "Balance (Rs.)", "Status");
        System.out.println("  " + "-".repeat(72));
        for (Account a : accounts) {
            System.out.printf("  %-12s %-20s %-10s %14.2f %10s%n",
                a.getAccountNumber(), a.getOwnerName(),
                a.getAccountType(), a.getBalance(),
                a.isFrozen() ? "FROZEN" : "Active");
        }
    }

    private void freezeAccount() {
        printSection("FREEZE ACCOUNT");
        String accNo = readString("Enter account number to freeze");

        try {
            bankService.setFrozen(accNo, true);
            success("Account " + accNo + " has been FROZEN.");
        } catch (BankingException e) {
            error(e.getMessage());
        }
    }

    private void unfreezeAccount() {
        printSection("UNFREEZE ACCOUNT");
        String accNo = readString("Enter account number to unfreeze");

        try {
            bankService.setFrozen(accNo, false);
            success("Account " + accNo + " has been UNFROZEN.");
        } catch (BankingException e) {
            error(e.getMessage());
        }
    }

    private void deleteAccount() {
        printSection("DELETE ACCOUNT");
        String accNo   = readString("Enter account number to delete");
        String confirm = readString("Type YES to confirm deletion");

        if (!"YES".equals(confirm)) {
            info("Deletion cancelled.");
            return;
        }
        try {
            bankService.deleteAccount(accNo);
            success("Account " + accNo + " deleted successfully.");
        } catch (BankingException e) {
            error(e.getMessage());
        }
    }

    // ── Input Helpers ──────────────────────────────────────────────────────────

    private String readString(String prompt) {
        System.out.print("  > " + prompt + ": ");
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                System.out.print("  > " + prompt + ": ");
                int val = Integer.parseInt(scanner.nextLine().trim());
                return val;
            } catch (NumberFormatException e) {
                error("Please enter a valid number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print("  > " + prompt + ": ");
                double val = Double.parseDouble(scanner.nextLine().trim());
                return val;
            } catch (NumberFormatException e) {
                error("Please enter a valid amount.");
            }
        }
    }

    // ── Print Helpers ──────────────────────────────────────────────────────────

    private void printHeader(String title) {
        String line = "=".repeat(60);
        System.out.println("\n" + line);
        System.out.println("  " + title);
        System.out.println(line);
    }

    private void printSection(String title) {
        System.out.println("\n--- " + title + " ---");
    }

    private void success(String msg) { System.out.println("  [SUCCESS] " + msg); }
    private void error(String msg)   { System.out.println("  [ERROR]   " + msg); }
    private void info(String msg)    { System.out.println("  [INFO]    " + msg); }
}
