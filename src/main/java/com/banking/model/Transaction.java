package com.banking.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {

    public enum Type {
        DEPOSIT, WITHDRAWAL, TRANSFER_IN, TRANSFER_OUT
    }

    private Long          id;
    private String        accountNumber;
    private Type          type;
    private double        amount;
    private double        balanceAfter;
    private String        description;
    private LocalDateTime createdAt;

    public Transaction() {}

    public Transaction(String accountNumber, Type type,
                       double amount, double balanceAfter, String description) {
        this.accountNumber = accountNumber;
        this.type          = type;
        this.amount        = amount;
        this.balanceAfter  = balanceAfter;
        this.description   = description;
    }

    // Getters & Setters
    public Long getId()                          { return id; }
    public void setId(Long id)                   { this.id = id; }

    public String getAccountNumber()             { return accountNumber; }
    public void setAccountNumber(String n)       { this.accountNumber = n; }

    public Type getType()                        { return type; }
    public void setType(Type type)               { this.type = type; }

    public double getAmount()                    { return amount; }
    public void setAmount(double a)              { this.amount = a; }

    public double getBalanceAfter()              { return balanceAfter; }
    public void setBalanceAfter(double b)        { this.balanceAfter = b; }

    public String getDescription()               { return description; }
    public void setDescription(String d)         { this.description = d; }

    public LocalDateTime getCreatedAt()          { return createdAt; }
    public void setCreatedAt(LocalDateTime c)    { this.createdAt = c; }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        double signed = (type == Type.WITHDRAWAL || type == Type.TRANSFER_OUT)
                        ? -amount : amount;
        return String.format("  [%s] %-14s | Amount: %+9.2f | Balance: %9.2f | %s",
            createdAt != null ? createdAt.format(fmt) : "N/A",
            type, signed, balanceAfter, description);
    }
}
