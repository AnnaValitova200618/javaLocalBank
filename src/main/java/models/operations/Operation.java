package models.operations;

import java.time.LocalDateTime;
import java.util.List;

import interfaces.Storage;
import models.Account;

public abstract class Operation {
    protected int id;
    protected int accountId;// id счёта, к которому относится операция
    protected double amount;
    protected String category;
    protected String description;
    protected LocalDateTime date;
    protected String type;// INCOME, EXPENSE, TRANSFER

    public Operation(int accountId, double amount, String category, String description) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма операции должна быть положительной");
        }
        this.accountId = accountId;
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.date = LocalDateTime.now();
    }

    // Геттеры
    public int getId() { return id; }
    public int getAccountId() { return accountId; }
    public double getAmount() { return amount; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public LocalDateTime getDate() { return date; }
    public String getType() { return type; }

    // Сеттер
    public void setId(int id) { this.id = id; }
    public void setDate(LocalDateTime date) { this.date = date; }
    public void setCategory(String category) { this.category = category; }

    @Override
    public String toString() {
        return String.format(
            "[%s] %s  | Сумма: %.2f | Категория: %s | Описание: %s",
            date.toLocalDate(), amount, category, description != null ? description : "-"
        );
    }
}
