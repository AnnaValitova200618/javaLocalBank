package services;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import interfaces.Storage;
import models.Account;
import models.operations.Expense;
import models.operations.Income;
import models.operations.Operation;
import models.operations.Transfer;
import utils.DbManager;

public class DatabaseStorage implements Storage {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    @Override
    public void saveAccount(Account account) {
        String sql = "INSERT INTO accounts(name, balance) VALUES (?, ?)";
        try (Connection conn = DbManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, account.getName());
            pstmt.setDouble(2, account.getBalance());
            pstmt.executeUpdate();
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    account.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось сохранить счёт", e);
    }
}

    @Override
    public void updateAccount(Account account) {
        String sql = "UPDATE accounts SET balance = ? WHERE id = ?";
        try (Connection conn = DbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, account.getBalance());
            pstmt.setInt(2, account.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось обновить счёт", e);
        }
    }

    @Override
    public void deleteAccount(String accountName) {
        String sql = "DELETE FROM accounts WHERE name = ?";
        try (Connection conn = DbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountName);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось удалить счёт", e);
        }
    }

    @Override
    public Account findAccountByName(String accountName) {
       String sql = "SELECT id, name, balance FROM accounts WHERE name = ?";
        try (Connection conn = DbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountName);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Account(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("balance")
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска счёта", e);
        }
        return null;
    }

    @Override
    public List<Account> getAllAccounts() {
        List<Account> accounts = new ArrayList<>();
        String sql = "SELECT id, name, balance FROM accounts";
        try (Connection conn = DbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                accounts.add(new Account(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getDouble("balance")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка загрузки счетов", e);
        }
        return accounts;
    }

    @Override
    public void saveOperation(Operation operation) {
        String sql;
        if (operation instanceof Transfer transfer) {
            sql = "INSERT INTO operations(account_id, target_account_id, amount, category, description, operation_date) VALUES (?, ?, ?, ?, ?, ?)";
        } else {
            sql = "INSERT INTO operations(account_id, amount, category, description, operation_date) VALUES (?, ?, ?, ?, ?)";
        }

        try (Connection conn = DbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, operation.getAccountId());
            int i = 2;
            if (operation instanceof Transfer transfer) {
                pstmt.setInt(i++, transfer.getTargetAccountId());
            }
            pstmt.setDouble(i++, operation.getAmount());
            pstmt.setString(i++, operation.getCategory());
            pstmt.setString(i++, operation.getDescription());
            pstmt.setString(i, operation.getDate().format(FORMATTER));
            System.out.println(operation.getCategory());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось сохранить операцию", e);
        }
    }

    // @Override
    // public List<Operation> getOperationsByAccount(String accountName) {
    //     Account account = findAccountByName(accountName);
    //     if (account == null) return List.of();
    //     return getOperationsByAccountId(account.getId());
    // }
    
    @Override
    public List<Operation> getOperationsByAccount(int accountId) {
        List<Operation> ops = new ArrayList<>();
        String sql = """
            SELECT id, account_id, target_account_id, amount, category, description, operation_date
            FROM operations
            WHERE account_id = ? OR target_account_id = ?
            ORDER BY operation_date DESC
            """;
        try (Connection conn = DbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, accountId);
            pstmt.setInt(2, accountId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ops.add(mapResultSetToOperation(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка загрузки операций", e);
        }
        return ops;
    }

    @Override
    public List<Operation> getAllOperations() {
        List<Operation> ops = new ArrayList<>();
        String sql = "SELECT id, account_id, target_account_id, amount, category, description, operation_date FROM operations ORDER BY operation_date DESC";
        try (Connection conn = DbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ops.add(mapResultSetToOperation(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка загрузки всех операций", e);
        }
        return ops;
    }

    private Operation mapResultSetToOperation(ResultSet rs) {
        try {
            int id = rs.getInt("id");
            int accountId = rs.getInt("account_id");
            double amount = rs.getDouble("amount");
            String category = rs.getString("category");
            String description = rs.getString("description");
            LocalDateTime date = LocalDateTime.parse(rs.getString("operation_date"), FORMATTER);

            if (rs.getObject("target_account_id") != null) {
                // Это Transfer
                int targetId = rs.getInt("target_account_id");
                Transfer t = new Transfer(accountId, targetId, amount, description);
                t.setId(id);
                t.setDate(date);
                t.setCategory(category);
                return t;
            } else {
                // Income или Expense — определяем по категории? или лучше хранить тип?
                // Для простоты: если категория "Доход" → Income, иначе Expense
                if ("Доход".equalsIgnoreCase(category) || "INCOME".equalsIgnoreCase(category)) {
                    Income inc = new Income(accountId, amount, category, description);
                    inc.setId(id);
                    inc.setDate(date);
                    return inc;
                } else {
                    Expense exp = new Expense(accountId, amount, category, description);
                    exp.setId(id);
                    exp.setDate(date);
                    return exp;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Ошибка маппинга операции", e);
        }
    }
}