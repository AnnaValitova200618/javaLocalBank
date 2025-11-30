package utils;
import java.util.List;
import java.util.Scanner;
import interfaces.Storage;
import interfaces.WalletService;
import models.Account;
import models.operations.Operation;
import services.DatabaseStorage;
import services.WalletServiceImpl;


public class runApp {
    public static void main(String[] args) {
         // Инициализация базы данных
         DbManager.initDatabase();

         // Создание зависимостей
         Storage storage = new DatabaseStorage();
         WalletService walletService = new WalletServiceImpl(storage);
        
         Scanner scanner = new Scanner(System.in, "UTF-8");
         boolean running = true;
 
         System.out.println("Добро пожаловать в приложение для учета финансов!\n");
 
         while (running) {
             System.out.println("\n=== ЧЕГО ЖЕЛАЕТЕ? ===");
             System.out.println("1. Создать счёт");
             System.out.println("2. Показать все счета");
             System.out.println("3. Показать баланс счёта");
             System.out.println("4. Удалить счёт");
             System.out.println("5. Добавить доход");
             System.out.println("6. Добавить расход");
             System.out.println("7. Перевод между счетами");
             System.out.println("8. История операций всех счётов");
             System.out.println("9. История операций конкретного счётов");
             System.out.println("0. Выход");
             System.out.print("Выберите действие: ");
 
             String choice = scanner.nextLine().trim();
 
             try {
                 switch (choice) {
                     case "1" -> {
                        
                        System.out.println("Введите название счета...");
                        String name = scanner.nextLine().trim();
                        System.out.println("Введите баланс...");
                        double balance = scanner.nextDouble();
                        scanner.nextLine();
                        walletService.createAccount(name, balance);
                        System.out.println("Счёт '" + name + "' создан!");
                     }
                     case "2" -> {
                        
                        List<Account> accounts = walletService.getAccounts();
                        for(int i = 0; i < accounts.size(); i++){
                            Account account = accounts.get(i);
                            System.out.println((i + 1) + ". " + account.getName() + " — " + account.getBalance() + " руб.");
                        }
                     }
                     case "3" -> {
                            System.out.println("Введите название счета...");
                            String name = scanner.nextLine().trim();
                            double balance = walletService.getBalance(name);
                            System.out.println("Баланс: " + balance + " руб.");
                     }
                     case "4" -> {

                        System.out.println("Введите название счета...");
                        String name = scanner.nextLine().trim();
                        walletService.deleteAccount(name);

                     }
                     case "5" -> {

                            System.out.println("Введите название счета...");
                            String name = scanner.nextLine().trim();
                            System.out.println("Введите категорию операции...");
                            String category = scanner.nextLine().trim();
                            System.out.println("Введите описание операции...");
                            String description = scanner.nextLine().trim();
                            System.out.println("Сумма дохода...");
                            double amount = scanner.nextDouble();
                            scanner.nextLine();
                            walletService.addIncome(name, amount, category, description);;
                            System.out.println("Доход создан!");
                     }
                     case "6" -> {
                        
                        System.out.println("Введите название счета...");
                        String name = scanner.nextLine().trim();
                        System.out.println("Введите категорию операции...");
                        String category = scanner.nextLine().trim();
                        System.out.println("Введите описание операции...");
                        String description = scanner.nextLine().trim();
                        System.out.println("Сумма расхода...");
                        double amount = scanner.nextDouble();
                        scanner.nextLine();
                        walletService.addExpense(name, amount, category, description);;
                        System.out.println("Расход создан!");
                     }
                     case "7" -> {
                        System.out.println("Введите название счета, с которого надо перевести...");
                        String from = scanner.nextLine().trim();
                        System.out.println("Введите название счета, на который надо перевести...");
                        String to = scanner.nextLine().trim();
                        System.out.println("Введите описание операции...");
                        String description = scanner.nextLine().trim();
                        System.out.println("Сумма перевода...");
                        double amount = scanner.nextDouble();
                        scanner.nextLine();
                        walletService.addTransfer(from, to, amount, description);;
                     }
                     case "8" -> {
                        
                        List<Operation> operations = walletService.getHistoryAllAccounts();
                        for(int i = 0; i < operations.size(); i++){
                            Operation operation = operations.get(i);
                            System.out.println((i+1));
                            System.out.println( "Название счета:  " + operation.getAccountId());//?
                            System.out.println( "Тип операции:  " + operation.getCategory());
                            System.out.println("   " + operation.toString()); 
                        }
                        
                     }
                     case "9" -> {
                        
                        System.out.println("Введите название счета...");
                        String name = scanner.nextLine().trim();
                        List<Operation> operations = walletService.getHistoryCertainAccount(name);

                        for(int i = 0; i < operations.size(); i++){
                            Operation operation = operations.get(i);
                            System.out.println((i+1));
                            System.out.println( "Тип операции:  " + operation.getCategory());
                            System.out.println("   " + operation.toString()); 
                        }
                     }
                     case "0" -> {
                         running = false;
                         System.out.println("До свидания!");
                     }
                     default -> System.out.println("Неверный выбор. Попробуйте снова.");
                 }
             } catch (Exception e) {
                 System.err.println("Ошибка: " + e.getMessage());
             }
         }
 
         scanner.close();
     }
}
