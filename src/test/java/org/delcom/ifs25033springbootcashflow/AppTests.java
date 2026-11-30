package org.delcom.ifs25033springbootcashflow;

import org.delcom.ifs25033springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25033springbootcashflow.domain.repository.ITransactionRepository;
import org.delcom.ifs25033springbootcashflow.domain.repository.IUserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:cashflow;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver"
})
class AppTests {
    @Autowired
    private ITransactionRepository transactionRepository;

    @Autowired
    private IUserRepository userRepository;

    private final List<Integer> createdTransactionIds = new ArrayList<>();

    @Test
    void contextLoads() {
    }

    @Test
    void jdbcRepositoryStoresTransactionsAndCalculatesBalance() {
        int userId = userRepository.findByUsername("admin").orElseThrow().getId();
        var income = transactionRepository.save(userId, "Gaji", 5_000_000, TransactionType.INCOME, null);
        createdTransactionIds.add(income.getId());
        var expense = transactionRepository.save(userId, "Belanja", 500_000, TransactionType.EXPENSE, null);
        createdTransactionIds.add(expense.getId());

        assertEquals(2, transactionRepository.findByUserId(userId).size());
        assertEquals(4_500_000, transactionRepository.getBalanceByUserId(userId));
    }

    @AfterEach
    void cleanUpTransactions() {
        for (Integer id : createdTransactionIds) {
            transactionRepository.deleteById(id);
        }
        createdTransactionIds.clear();
    }
}
