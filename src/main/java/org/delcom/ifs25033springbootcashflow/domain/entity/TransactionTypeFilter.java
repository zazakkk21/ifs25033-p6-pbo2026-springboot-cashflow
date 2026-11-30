package org.delcom.ifs25033springbootcashflow.domain.entity;

public enum TransactionTypeFilter {
    ALL,
    INCOME,
    EXPENSE;

    public String label() {
        return switch (this) {
            case ALL -> "Semua tipe";
            case INCOME -> "Pemasukan";
            case EXPENSE -> "Pengeluaran";
        };
    }

    public boolean matches(Transaction transaction) {
        return this == ALL || name().equals(transaction.getType().name());
    }
}
