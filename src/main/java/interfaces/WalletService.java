package interfaces;
import models.Account;
import models.operations.Operation;
import java.util.List;

public interface WalletService {

    List<Account> getAccounts();
    void createAccount(String name, double balance);
    double getBalance(String name);
    void deleteAccount(String name);

    void addIncome(String name, double amount, String category, String description);
    void addExpense(String name, double amount, String category, String description);
    void addTransfer(String from, String to, double amount, String description);
    List<Operation> getHistoryAllAccounts();
    List<Operation> getHistoryCertainAccount(String name);
} 
