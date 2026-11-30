package org.delcom.ifs25033springbootcashflow.usecase;

import org.delcom.ifs25033springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25033springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25033springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25033springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs25033springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25033springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25033springbootcashflow.domain.repository.ITransactionRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class FinanceUseCase {
    private final ITransactionRepository transactionRepository;

    public FinanceUseCase(ITransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public List<Transaction> getTransactionsByUser(int userId) {
        return listTransactions(userId, null, TransactionTypeFilter.ALL, SortOption.NEWEST_FIRST);
    }

    public List<Transaction> listTransactions(
            int userId,
            String keyword,
            TransactionTypeFilter typeFilter,
            SortOption sortOption
    ) {
        TransactionTypeFilter filter = typeFilter == null ? TransactionTypeFilter.ALL : typeFilter;
        SortOption sort = sortOption == null ? SortOption.NEWEST_FIRST : sortOption;
        Stream<Transaction> stream = transactionRepository.findByUserId(userId).stream().filter(filter::matches);
        if (keyword != null && !keyword.isBlank()) {
            String query = keyword.trim().toLowerCase();
            stream = stream.filter(transaction -> transaction.getDescription().toLowerCase().contains(query));
        }
        return stream.sorted(sort.comparator()).toList();
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public Transaction addTransaction(
            int userId,
            String description,
            long amount,
            TransactionType type,
            String proofPath
    ) throws ValidationException {
        validateTransaction(description, amount, type);
        return transactionRepository.save(userId, description.trim(), amount, type, proofPath);
    }

    public void removeTransactionForUser(int userId, int transactionId)
            throws EntityNotFoundException, ValidationException {
        Transaction transaction = requireOwnedTransaction(userId, transactionId);
        if (!transactionRepository.deleteById(transaction.getId())) {
            throw new EntityNotFoundException(transactionId);
        }
    }

    public void removeTransaction(int transactionId) throws EntityNotFoundException {
        if (!transactionRepository.deleteById(transactionId)) {
            throw new EntityNotFoundException(transactionId);
        }
    }

    public void updateProofForUser(int userId, int transactionId, String proofPath)
            throws EntityNotFoundException, ValidationException {
        if (proofPath == null || proofPath.isBlank()) {
            throw new ValidationException("Path bukti transaksi tidak boleh kosong");
        }
        Transaction transaction = requireOwnedTransaction(userId, transactionId);
        transaction.changeProofPath(proofPath);
        transactionRepository.update(transaction);
    }

    public long getBalance(int userId) {
        return transactionRepository.getBalanceByUserId(userId);
    }

    private Transaction requireOwnedTransaction(int userId, int transactionId)
            throws EntityNotFoundException, ValidationException {
        Optional<Transaction> found = transactionRepository.findById(transactionId);
        if (found.isEmpty()) {
            throw new EntityNotFoundException(transactionId);
        }
        Transaction transaction = found.get();
        if (transaction.getUserId() != userId) {
            throw new ValidationException("Transaksi tidak dimiliki pengguna ini");
        }
        return transaction;
    }

    private void validateTransaction(String description, long amount, TransactionType type)
            throws ValidationException {
        if (description == null || description.isBlank()) {
            throw new ValidationException("Deskripsi transaksi tidak boleh kosong");
        }
        if (amount <= 0) {
            throw new ValidationException("Nominal transaksi harus lebih dari nol");
        }
        if (type == null) {
            throw new ValidationException("Tipe transaksi harus dipilih");
        }
    }
}
