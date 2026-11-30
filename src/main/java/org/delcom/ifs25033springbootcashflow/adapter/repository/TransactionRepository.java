package org.delcom.ifs25033springbootcashflow.adapter.repository;

import org.delcom.ifs25033springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25033springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25033springbootcashflow.domain.repository.ITransactionRepository;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class TransactionRepository extends InMemoryRepository<Transaction, Integer>
        implements ITransactionRepository {
    private final AtomicInteger idCounter = new AtomicInteger();

    public TransactionRepository() {
        super(Transaction::getId);
    }

    @Override
    public Transaction save(int userId, String description, long amount, TransactionType type, String proofPath) {
        return save(new Transaction(idCounter.incrementAndGet(), userId, description, amount, type, proofPath));
    }

    @Override
    public List<Transaction> findByUserId(int userId) {
        return findBy(transaction -> transaction.getUserId() == userId);
    }

    @Override
    public long getBalanceByUserId(int userId) {
        return findByUserId(userId).stream()
                .mapToLong(transaction -> transaction.getType() == TransactionType.INCOME
                        ? transaction.getAmount()
                        : -transaction.getAmount())
                .sum();
    }
}
