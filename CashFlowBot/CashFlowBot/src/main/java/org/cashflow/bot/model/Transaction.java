// Transaction.java
package org.cashflow.bot.model;
import java.time.LocalDateTime;
import java.util.UUID;

public final class Transaction {
    private final UUID transactionId;
    private final long userId; //У новых аккаунтов ID часто больше 3 000 000 000
    private final double amount; // + доход, - = расход
    private final String category;
    private final LocalDateTime timestamp;


    public Transaction(long userId, double amount, String category, LocalDateTime timestamp){
        this.userId = userId;
        this.amount = amount;
        this.category = category;
        this.timestamp = timestamp;
        this.transactionId = UUID.randomUUID();
    }

    //гетеры
    public long getUserId() { return userId; }
    public double getAmount() {return amount;}
    public String getCategory() {return category;}
    public LocalDateTime getTimestamp() {return timestamp;} //время и дата, когда была сделана транзакция
    public UUID getTransactionId() {return transactionId;}

}
//мы рассматриваем ситуацию того, что пользователь
// прислушивается к боту и расплачивается самыми
// выгодными способами(относительно кэшбеков)

