package org.delcom.ifs25033springbootcashflow.adapter.repository;

import org.delcom.ifs25033springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25033springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25033springbootcashflow.domain.repository.ITransactionRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class JdbcTransactionRepository implements ITransactionRepository {
    private final DataSource dataSource;

    public JdbcTransactionRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Transaction> findAll() {
        return queryTransactions("SELECT * FROM transactions ORDER BY created_at DESC, id DESC", null);
    }

    @Override
    public List<Transaction> findByUserId(int userId) {
        return queryTransactions(
                "SELECT * FROM transactions WHERE user_id = ? ORDER BY created_at DESC, id DESC",
                statement -> statement.setInt(1, userId));
    }

    @Override
    public Optional<Transaction> findById(Integer id) {
        List<Transaction> found = queryTransactions("SELECT * FROM transactions WHERE id = ?", statement ->
                statement.setInt(1, id));
        return found.stream().findFirst();
    }

    @Override
    public Transaction save(Transaction entity) {
        return save(entity.getUserId(), entity.getDescription(), entity.getAmount(), entity.getType(),
                entity.getProofPath());
    }

    @Override
    public Transaction save(
            int userId,
            String description,
            long amount,
            TransactionType type,
            String proofPath
    ) {
        LocalDateTime createdAt = LocalDateTime.now();
        String sql = """
                INSERT INTO transactions (user_id, description, amount, type, proof_path, created_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, userId);
            statement.setString(2, description);
            statement.setLong(3, amount);
            statement.setString(4, type.name());
            statement.setString(5, proofPath);
            statement.setTimestamp(6, Timestamp.valueOf(createdAt));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new IllegalStateException("Gagal mendapatkan ID transaksi baru");
                }
                return new Transaction(keys.getInt(1), userId, description, amount, type, proofPath, createdAt);
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal menyimpan transaksi", ex);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM transactions WHERE id = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal menghapus transaksi", ex);
        }
    }

    @Override
    public void update(Transaction entity) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE transactions SET proof_path = ? WHERE id = ?")) {
            if (entity.getProofPath() == null) {
                statement.setNull(1, Types.VARCHAR);
            } else {
                statement.setString(1, entity.getProofPath());
            }
            statement.setInt(2, entity.getId());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal memperbarui bukti transaksi", ex);
        }
    }

    @Override
    public List<Transaction> findBy(Predicate<Transaction> predicate) {
        return findAll().stream().filter(predicate).toList();
    }

    @Override
    public long getBalanceByUserId(int userId) {
        String sql = """
                SELECT COALESCE(SUM(CASE WHEN type = 'INCOME' THEN amount ELSE -amount END), 0)
                FROM transactions WHERE user_id = ?
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getLong(1);
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal menghitung saldo pengguna", ex);
        }
    }

    private List<Transaction> queryTransactions(String sql, SqlBinder binder) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (binder != null) {
                binder.bind(statement);
            }
            try (ResultSet result = statement.executeQuery()) {
                List<Transaction> transactions = new ArrayList<>();
                while (result.next()) {
                    transactions.add(mapRow(result));
                }
                return transactions;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal membaca transaksi", ex);
        }
    }

    private static Transaction mapRow(ResultSet result) throws SQLException {
        return new Transaction(
                result.getInt("id"),
                result.getInt("user_id"),
                result.getString("description"),
                result.getLong("amount"),
                TransactionType.valueOf(result.getString("type")),
                result.getString("proof_path"),
                result.getTimestamp("created_at").toLocalDateTime()
        );
    }

    @FunctionalInterface
    private interface SqlBinder {
        void bind(PreparedStatement statement) throws SQLException;
    }
}
