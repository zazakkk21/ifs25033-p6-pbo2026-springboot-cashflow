package org.delcom.ifs25033springbootcashflow.adapter.presenter;

import org.delcom.ifs25033springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25033springbootcashflow.domain.entity.TransactionType;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class FinancePresenter {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Locale INDONESIAN = Locale.forLanguageTag("id-ID");

    public String formatAmount(long amount) {
        return NumberFormat.getCurrencyInstance(INDONESIAN).format(amount);
    }

    public String formatDate(Transaction transaction) {
        return transaction.getCreatedAt().format(DATE_FORMAT);
    }

    public String formatType(TransactionType type) {
        return type.label();
    }
}
