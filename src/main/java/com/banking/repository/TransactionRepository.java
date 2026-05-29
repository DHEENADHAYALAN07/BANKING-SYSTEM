package com.banking.repository;

import com.banking.model.Transaction;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TransactionRepository {

    private final JdbcTemplate jdbc;

    public TransactionRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Transaction> MAPPER = (rs, rowNum) -> {
        Transaction t = new Transaction();
        t.setId(rs.getLong("id"));
        t.setAccountNumber(rs.getString("account_number"));
        t.setType(Transaction.Type.valueOf(rs.getString("type")));
        t.setAmount(rs.getDouble("amount"));
        t.setBalanceAfter(rs.getDouble("balance_after"));
        t.setDescription(rs.getString("description"));
        t.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return t;
    };

    public void save(Transaction tx) {
        String sql = "INSERT INTO transactions (account_number, type, amount, balance_after, description) "
                   + "VALUES (?, ?, ?, ?, ?)";
        jdbc.update(sql,
            tx.getAccountNumber(),
            tx.getType().name(),
            tx.getAmount(),
            tx.getBalanceAfter(),
            tx.getDescription());
    }

    public List<Transaction> findByAccountNumber(String accountNumber) {
        String sql = "SELECT * FROM transactions WHERE account_number = ? ORDER BY created_at DESC";
        return jdbc.query(sql, MAPPER, accountNumber);
    }
}
