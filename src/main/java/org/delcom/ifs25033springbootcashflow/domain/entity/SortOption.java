package org.delcom.ifs25033springbootcashflow.domain.entity;

import java.util.Comparator;

public enum SortOption {
    NEWEST_FIRST(Comparator.comparing(Transaction::getCreatedAt).thenComparing(Transaction::getId).reversed()),
    OLDEST_FIRST(Comparator.comparing(Transaction::getCreatedAt).thenComparing(Transaction::getId)),
    AMOUNT_ASC(Comparator.comparingLong(Transaction::getAmount)),
    AMOUNT_DESC(Comparator.comparingLong(Transaction::getAmount).reversed());

    private final Comparator<Transaction> comparator;

    SortOption(Comparator<Transaction> comparator) {
        this.comparator = comparator;
    }

    public Comparator<Transaction> comparator() {
        return comparator;
    }

    public String label() {
        return switch (this) {
            case NEWEST_FIRST -> "Terbaru";
            case OLDEST_FIRST -> "Terlama";
            case AMOUNT_ASC -> "Nominal terkecil";
            case AMOUNT_DESC -> "Nominal terbesar";
        };
    }
}