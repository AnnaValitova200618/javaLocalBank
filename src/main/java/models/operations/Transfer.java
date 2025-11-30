package models.operations;

import java.time.LocalDateTime;

public class Transfer extends Operation {
    private int targetAccountId; // ← новый счёт — получатель

    public Transfer(int accountId, int targetAccountId, double amount, String description) {
        super(accountId, amount, "-", description); 
        this.targetAccountId = targetAccountId;
        this.type = "TRANSFER";
        this.date = LocalDateTime.now();
    }

    public int getTargetAccountId() {
        return targetAccountId;
    }

    @Override
    public String toString() {
        return "[ПЕРЕВОД] " + amount + " руб. со счёта #" + accountId + " на счёт #" + targetAccountId + super.toString();
    }
}

    
