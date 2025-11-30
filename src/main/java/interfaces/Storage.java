package interfaces;

import java.util.List;

import models.Account;
import models.operations.Operation;

public interface Storage {
    
    //Управление счетами
    void saveAccount(Account account);
    void updateAccount(Account account);
    void deleteAccount(String accountName);
    Account findAccountByName(String accountName);
    List<Account> getAllAccounts();

    //Работа с операциями
    void saveOperation(Operation operation);
    List<Operation> getOperationsByAccount(int accountId);
    List<Operation> getAllOperations();
}
