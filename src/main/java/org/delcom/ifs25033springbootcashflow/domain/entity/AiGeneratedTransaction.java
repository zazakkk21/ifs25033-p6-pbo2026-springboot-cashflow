package org.delcom.ifs25033springbootcashflow.domain.entity;

public record AiGeneratedTransaction(String description, long amount, TransactionType type) {
    public AiGeneratedTransaction {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Deskripsi transaksi tidak boleh kosong");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Nominal transaksi harus lebih dari nol");
        }
        if (type == null) {
            throw new IllegalArgumentException("Tipe transaksi tidak boleh kosong");
        }
        description = description.trim();
    }
}
