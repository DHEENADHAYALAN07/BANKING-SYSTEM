package com.banking.service;

import com.banking.exception.BankingException;
import com.banking.model.Account;
import com.banking.model.AccountType;
import com.banking.model.Transaction;
import com.banking.repository.AccountRepository;
import com.banking.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BankService {

    private static final double MIN_SAVINGS = 500.0;
    private static final double MIN_CURRENT = 1000.0;
    private static final double MAX_WITHDRAW = 50_000.0;

    private final AccountRepository     accountRepo;
    private final TransactionRepository txRepo;

    public BankService(AccountRepository accountRepo, TransactionRepository txRepo) {
        this.accountRepo = accountRepo;
        this.txRepo      = txRepo;
    }

    // ── Create Account ─────────────────────────────────────────────────────────

    @Transactional
    public Account createAccount(String ownerName, AccountType type,
                                 double initialDeposit, String pin) {
        validatePin(pin);
        double minDeposit = (type == AccountType.SAVINGS) ? MIN_SAVINGS : MIN_CURRENT;
        if (initialDeposit < minDeposit) {
            throw new BankingException(
                String.format("Minimum deposit for %s account is Rs.%.2f", type, minDeposit));
        }

        String accNo   = generateAccountNumber();
        Account account = new Account(accNo, ownerName, type, initialDeposit, pin);
        accountRepo.save(account);

        txRepo.save(new Transaction(accNo, Transaction.Type.DEPOSIT,
            initialDeposit, initialDeposit, "Account opening deposit"));

        return accountRepo.findByAccountNumber(accNo)
            .orElseThrow(() -> new BankingException("Account creation failed."));
    }

    // ── Deposit ────────────────────────────────────────────────────────────────

    @Transactional
    public Account deposit(String accNo, double amount) {
        validateAmount(amount);
        Account account   = getOrThrow(accNo);
        double newBalance = account.getBalance() + amount;

        accountRepo.updateBalance(accNo, newBalance);
        txRepo.save(new Transaction(accNo, Transaction.Type.DEPOSIT,
            amount, newBalance, "Cash deposit"));

        account.setBalance(newBalance);
        return account;
    }

    // ── Withdraw ───────────────────────────────────────────────────────────────

    @Transactional
    public Account withdraw(String accNo, double amount) {
        validateAmount(amount);
        Account account = getOrThrow(accNo);

        if (amount > MAX_WITHDRAW)
            throw new BankingException(
                String.format("Withdrawal limit per transaction is Rs.%.2f", MAX_WITHDRAW));

        double minBalance = (account.getAccountType() == AccountType.SAVINGS)
            ? MIN_SAVINGS : MIN_CURRENT;

        if (account.getBalance() - amount < minBalance)
            throw new BankingException(
                String.format("Insufficient funds. Minimum balance Rs.%.2f must be maintained.", minBalance));

        double newBalance = account.getBalance() - amount;
        accountRepo.updateBalance(accNo, newBalance);
        txRepo.save(new Transaction(accNo, Transaction.Type.WITHDRAWAL,
            amount, newBalance, "Cash withdrawal"));

        account.setBalance(newBalance);
        return account;
    }

    // ── Transfer ───────────────────────────────────────────────────────────────

    @Transactional
    public void transfer(String fromAccNo, String toAccNo, double amount) {
        validateAmount(amount);
        if (fromAccNo.equals(toAccNo))
            throw new BankingException("Cannot transfer to the same account.");

        Account from = getOrThrow(fromAccNo);
        Account to   = getOrThrow(toAccNo);

        if (to.isFrozen())
            throw new BankingException("Recipient account is frozen.");

        double minBalance = (from.getAccountType() == AccountType.SAVINGS)
            ? MIN_SAVINGS : MIN_CURRENT;

        if (from.getBalance() - amount < minBalance)
            throw new BankingException(
                String.format("Insufficient funds. Minimum balance Rs.%.2f must be maintained.", minBalance));

        double fromNew = from.getBalance() - amount;
        double toNew   = to.getBalance()   + amount;

        accountRepo.updateBalance(fromAccNo, fromNew);
        accountRepo.updateBalance(toAccNo,   toNew);

        txRepo.save(new Transaction(fromAccNo, Transaction.Type.TRANSFER_OUT,
            amount, fromNew, "Transfer to " + toAccNo));
        txRepo.save(new Transaction(toAccNo, Transaction.Type.TRANSFER_IN,
            amount, toNew, "Transfer from " + fromAccNo));
    }

    // ── Freeze / Unfreeze ──────────────────────────────────────────────────────

    @Transactional
    public void setFrozen(String accNo, boolean freeze) {
        getOrThrow(accNo);
        accountRepo.updateFrozenStatus(accNo, freeze);
    }

    // ── Delete Account ─────────────────────────────────────────────────────────

    @Transactional
    public void deleteAccount(String accNo) {
        getOrThrow(accNo);
        accountRepo.delete(accNo);
    }

    // ── Queries ────────────────────────────────────────────────────────────────

    public Account getOrThrow(String accNo) {
        return accountRepo.findByAccountNumber(accNo)
            .orElseThrow(() -> new BankingException("Account not found: " + accNo));
    }

    public List<Account> getAllAccounts() {
        return accountRepo.findAll();
    }

    public List<Transaction> getTransactions(String accNo) {
        getOrThrow(accNo);
        return txRepo.findByAccountNumber(accNo);
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private String generateAccountNumber() {
        String accNo;
        do {
            accNo = "ACC" + (100000 + (int)(Math.random() * 900000));
        } while (accountRepo.existsByAccountNumber(accNo));
        return accNo;
    }

    private void validateAmount(double amount) {
        if (amount <= 0) throw new BankingException("Amount must be greater than zero.");
    }

    private void validatePin(String pin) {
        if (pin == null || !pin.matches("\\d{4}"))
            throw new BankingException("PIN must be exactly 4 digits.");
    }
}
