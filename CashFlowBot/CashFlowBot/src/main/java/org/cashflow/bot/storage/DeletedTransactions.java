package org.cashflow.bot.storage;
import org.cashflow.bot.model.Transaction;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DeletedTransactions {
    private final Map<UUID, Transaction> deletedTransactions = new HashMap<>();

    public void deleteTransaction(UUID transactionId, Transaction transaction){
        deletedTransactions.put(transactionId, transaction);
    }

    public boolean isDeleted(UUID transactionId){
        return deletedTransactions.containsKey(transactionId);
    }

}
