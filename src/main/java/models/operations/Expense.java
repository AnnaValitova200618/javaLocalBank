package models.operations;


public class Expense extends Operation {
    public Expense(int accountId, double amount, String category, String description) {
        super(accountId, amount, category, description);
        this.type = "EXPENSE";
    }

    @Override
    public String toString() {
        return "[РАСХОД] " + super.toString();
    }
}
