package services;
import java.util.List;
import exceptions.AccountNotEmptyException;
import exceptions.AccountNotFoundException;
import exceptions.InsufficientFundsException;
import exceptions.InvalidAmountException;
import interfaces.Storage;
import interfaces.WalletService;
import models.Account;
import models.operations.Expense;
import models.operations.Income;
import models.operations.Operation;
import models.operations.Transfer;

public class WalletServiceImpl implements WalletService {

    private final Storage storage;

    public WalletServiceImpl(Storage storage) {
        this.storage = storage;
    }

    @Override
    public List<Account> getAccounts() {
        return storage.getAllAccounts();
    }

    @Override
    public void createAccount(String name, double balance) {
        if (balance < 0) {
            throw new InvalidAmountException("Начальный баланс не может быть отрицательным");
        }
        Account account = new Account(name, balance);
        storage.saveAccount(account);
    }

    @Override
    public double getBalance(String name) {
        Account account = storage.findAccountByName(name);
        if (account == null) {
            throw new AccountNotFoundException("Счёт '" + name + "' не найден");
        }
        return account.getBalance();
    }

    @Override
    public void deleteAccount(String name) {
        Account account = storage.findAccountByName(name);
        if (account == null) {
            throw new AccountNotFoundException("Счёт '" + name + "' не найден");
        }
        if (account.getBalance() != 0) {
            throw new AccountNotEmptyException("Нельзя удалить счёт с ненулевым балансом");
        }
        storage.deleteAccount(name);
    }

    @Override
    public void addIncome(String name, double amount, String category, String description) {
        if (amount <= 0) {
            throw new InvalidAmountException("Сумма дохода должна быть положительной");
        }
        Account account = storage.findAccountByName(name);
        if (account == null) {
            throw new AccountNotFoundException("Счёт '" + name + "' не найден");
        }
        account.deposit(amount);
        storage.updateAccount(account);
        Income income = new Income(account.getId(), amount, category, description);
        storage.saveOperation(income);
    }

    @Override
    public void addExpense(String name, double amount, String category, String description) {
        if (amount <= 0) {
            throw new InvalidAmountException("Сумма расхода должна быть положительной");
        }
        Account account = storage.findAccountByName(name);
        if (account == null) {
            throw new AccountNotFoundException("Счёт '" + name + "' не найден");
        }
        if (account.getBalance() < amount) {
            throw new InsufficientFundsException("Недостаточно средств на счёте для выполнения расхода");
        }
        account.withdraw(amount);
        storage.updateAccount(account);
        Expense expense = new Expense(account.getId(), amount, category, description);
        storage.saveOperation(expense);
    }

    @Override
    public void addTransfer(String fromName, String toName, double amount, String description) {
        if (amount <= 0) {
            throw new InvalidAmountException("Сумма перевода должна быть положительной");
        }
        Account from = storage.findAccountByName(fromName);
        Account to = storage.findAccountByName(toName);
        if (from == null) {
            throw new AccountNotFoundException("Счёт-источник '" + fromName + "' не найден");
        }
        if (to == null) {
            throw new AccountNotFoundException("Счёт-получатель '" + toName + "' не найден");
        }
        if (from.getBalance() < amount) {
            throw new InsufficientFundsException("Недостаточно средств на счёте-источнике для перевода");
        }

        from.withdraw(amount);
        to.deposit(amount);
        storage.updateAccount(from);
        storage.updateAccount(to);

        Transfer transfer = new Transfer(from.getId(), to.getId(), amount, description);
        storage.saveOperation(transfer);
    }

    @Override
    public List<Operation> getHistoryAllAccounts() {
        return storage.getAllOperations();
    }

    @Override
    public List<Operation> getHistoryCertainAccount(String name) {
        Account account = storage.findAccountByName(name);
        if (account == null) {
            throw new AccountNotFoundException("Счёт '" + name + "' не найден");
        }
        return storage.getOperationsByAccount(account.getId());
    }

    
}