package org.delcom.ifs25033cashflow.domain.repository;

import org.delcom.ifs25033cashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25033cashflow.domain.exception.DomainException;

import java.util.List;

public interface IFinanceAiService {
    List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException;
}
