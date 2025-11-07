package org.cashflow.bot.storage;

import org.cashflow.bot.model.Transaction;
import java.util.ArrayList;

public class InMemoryStorage {
    private final ArrayList<Transaction> transaction = new ArrayList<>();

    public void addTransaction(Transaction transaction) {
        this.transaction.add(transaction);
    }

    public ArrayList<Transaction> getTransaction() {
        return new ArrayList<>(transaction);

    }

    public ArrayList<Transaction> getByUserId(long userId) {
        ArrayList<Transaction> transactions = new ArrayList<>();
        for (Transaction transaction : transaction) {
            if (transaction.getUserId() == userId) {
                transactions.add(transaction);
            }
        }
        return transactions;
    }

    public ArrayList<Transaction> getByCategory(String category) {
        ArrayList<Transaction> transactions = new ArrayList<>();
        for (Transaction transaction : transaction) {
            if (transaction.getCategory().equals(category)) {
                transactions.add(transaction);
            }
        }
        return transactions;
    }
}

