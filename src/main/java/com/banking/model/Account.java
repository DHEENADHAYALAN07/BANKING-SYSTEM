package com.banking.model;

import java.time.LocalDateTime;

public class Account {

    private Long          id;
    private String        accountNumber;
    private String        ownerName;
    private AccountType   accountType;
    private double        balance;
    private String        pin;
    private boolean       frozen;
    private LocalDateTime createdAt;

    public Account() {}

    public Account(String accountNumber, String ownerName,
                   AccountType accountType, double balance, String pin) {
        this.accountNumber = accountNumber;
        this.ownerName     = ownerName;
        this.accountType   = accountType;
        this.balance       = balance;
        this.pin           = pin;
        this.frozen        = false;
    }

    // Getters & Setters
    public Long getId()                          { return id; }
    public void setId(Long id)                   { this.id = id; }

    public String getAccountNumber()             { return accountNumber; }
    public void setAccountNumber(String n)       { this.accountNumber = n; }

    public String getOwnerName()                 { return ownerName; }
    public void setOwnerName(String n)           { this.ownerName = n; }

    public AccountType getAccountType()          { return accountType; }
    public void setAccountType(AccountType t)    { this.accountType = t; }

    public double getBalance()                   { return balance; }
    public void setBalance(double b)             { this.balance = b; }

    public String getPin()                       { return pin; }
    public void setPin(String pin)               { this.pin = pin; }

    public boolean isFrozen()                    { return frozen; }
    public void setFrozen(boolean frozen)        { this.frozen = frozen; }

    public LocalDateTime getCreatedAt()          { return createdAt; }
    public void setCreatedAt(LocalDateTime c)    { this.createdAt = c; }

    @Override
    public String toString() {
        return String.format(
            "Account[number=%s, owner=%s, type=%s, balance=%.2f, status=%s]",
            accountNumber, ownerName, accountType, balance,
            frozen ? "FROZEN" : "Active");
    }
}
