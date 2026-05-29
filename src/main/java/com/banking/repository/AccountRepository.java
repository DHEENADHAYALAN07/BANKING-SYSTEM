package com.banking.repository;

import com.banking.model.Account;
import com.banking.model.AccountType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AccountRepository {

    private final JdbcTemplate jdbc;

    public AccountRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Account> MAPPER = (rs, rowNum) -> {
        Account a = new Account();
        a.setId(rs.getLong("id"));
        a.setAccountNumber(rs.getString("account_number"));
        a.setOwnerName(rs.getString("owner_name"));
        a.setAccountType(AccountType.valueOf(rs.getString("account_type")));
        a.setBalance(rs.getDouble("balance"));
        a.setPin(rs.getString("pin"));
        a.setFrozen(rs.getBoolean("is_frozen"));
        a.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return a;
    };

    public void save(Account account) {
        String sql = "INSERT INTO accounts (account_number, owner_name, account_type, balance, pin, is_frozen) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        jdbc.update(sql,
            account.getAccountNumber(),
            account.getOwnerName(),
            account.getAccountType().name(),
            account.getBalance(),
            account.getPin(),
            account.isFrozen());
    }

    public Optional<Account> findByAccountNumber(String accountNumber) {
        String sql = "SELECT * FROM accounts WHERE account_number = ?";
        List<Account> result = jdbc.query(sql, MAPPER, accountNumber);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    public List<Account> findAll() {
        return jdbc.query("SELECT * FROM accounts ORDER BY created_at DESC", MAPPER);
    }

    public void updateBalance(String accountNumber, double newBalance) {
        jdbc.update("UPDATE accounts SET balance = ? WHERE account_number = ?",
            newBalance, accountNumber);
    }

    public void updateFrozenStatus(String accountNumber, boolean frozen) {
        jdbc.update("UPDATE accounts SET is_frozen = ? WHERE account_number = ?",
            frozen, accountNumber);
    }

    public void delete(String accountNumber) {
        jdbc.update("DELETE FROM accounts WHERE account_number = ?", accountNumber);
    }

    public boolean existsByAccountNumber(String accountNumber) {
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM accounts WHERE account_number = ?",
            Integer.class, accountNumber);
        return count != null && count > 0;
    }
}
