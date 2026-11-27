package org.delcom.ifs25033cashflow.domain.repository;

import org.delcom.ifs25033cashflow.domain.entity.Transaction;
import org.delcom.ifs25033cashflow.domain.entity.TransactionType;

import java.util.List;

public interface ITransactionRepository extends IRepository<Transaction, Integer> {
    Transaction save(int userId, String description, long amount, TransactionType type, String proofPath);

    List<Transaction> findByUserId(int userId);

    long getBalanceByUserId(int userId);
}
