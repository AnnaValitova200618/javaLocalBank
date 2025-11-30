package models;



public class Account {
    private int id;
    private String name;
    private double balance;
    
    
    public Account(String name, double initialBalance) {
        this.name = name;
        this.balance = initialBalance;
        
    }
    
    public Account(int id, String name, double balance) {
        this.id = id;
        this.name = name;
        this.balance = balance;
        
    }
    
    // Геттеры
    public int getId() { return id; }
    public String getName() { return name; }
    public double getBalance() { return balance; }
    
    
    // Сеттеры
    public void setId(int id) { this.id = id; }
    public void setBalance(double balance) { this.balance = balance; }
    
    public void deposit(double amount) {
        this.balance += amount;
    }
    
    public void withdraw(double amount) {
        this.balance -= amount;
    }
    
}
