package models.operations;

public class Income extends Operation {
    public Income(int accountId, double amount, String category, String description) {
        super(accountId, amount, category, description);
        this.type = "INCOME";
    }

    @Override
    public String toString() {
        return "[ДОХОД] " + super.toString();
    }
}
