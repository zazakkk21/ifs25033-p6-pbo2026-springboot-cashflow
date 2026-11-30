package org.delcom.ifs25033springbootcashflow;

import org.delcom.ifs25033springbootcashflow.adapter.repository.TransactionRepository;
import org.delcom.ifs25033springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25033springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25033springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25033springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs25033springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25033springbootcashflow.usecase.FinanceUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FinanceUseCaseTests {
    private TransactionRepository repository;
    private FinanceUseCase finance;

    @BeforeEach
    void setUp() {
        repository = new TransactionRepository();
        finance = new FinanceUseCase(repository);
    }

    @Test
    void calculatesIncomeMinusExpensePerUser() throws ValidationException {
        finance.addTransaction(7, "Gaji", 5_000_000, TransactionType.INCOME, null);
        finance.addTransaction(7, "Makan", 500_000, TransactionType.EXPENSE, null);
        finance.addTransaction(8, "Bonus", 3_000_000, TransactionType.INCOME, null);

        assertEquals(4_500_000, finance.getBalance(7));
        assertEquals(3_000_000, finance.getBalance(8));
    }

    @Test
    void searchesFiltersAndSortsTransactions() throws ValidationException {
        finance.addTransaction(7, "Gaji bulanan", 5_000_000, TransactionType.INCOME, null);
        finance.addTransaction(7, "Makan siang", 50_000, TransactionType.EXPENSE, null);
        finance.addTransaction(7, "Bonus tahunan", 250_000, TransactionType.INCOME, null);

        List<Transaction> income = finance.listTransactions(
                7, "a", TransactionTypeFilter.INCOME, SortOption.AMOUNT_ASC);

        assertEquals(2, income.size());
        assertEquals(250_000, income.get(0).getAmount());
        assertEquals("Bonus tahunan", income.get(0).getDescription());
    }

    @Test
    void rejectsBlankDescriptionAndNonPositiveAmounts() {
        assertThrows(ValidationException.class,
                () -> finance.addTransaction(7, " ", 10, TransactionType.INCOME, null));
        assertThrows(ValidationException.class,
                () -> finance.addTransaction(7, "Valid", 0, TransactionType.EXPENSE, null));
        assertThrows(ValidationException.class,
                () -> finance.addTransaction(7, "Valid", -1, TransactionType.EXPENSE, null));
    }

    @Test
    void userCannotDeleteAnotherUsersTransaction() throws ValidationException {
        Transaction transaction = finance.addTransaction(8, "Belanja", 10_000, TransactionType.EXPENSE, null);

        assertThrows(ValidationException.class, () -> finance.removeTransactionForUser(7, transaction.getId()));
        assertEquals(1, finance.getTransactionsByUser(8).size());
    }
}
