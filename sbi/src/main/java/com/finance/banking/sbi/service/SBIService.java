package com.finance.banking.sbi.service;

import com.finance.banking.sbi.dao.SBIDAO;
import com.finance.banking.sbi.models.InterBankTransactionDTO;
import com.finance.banking.sbi.models.Transaction;
import org.springframework.stereotype.Service;

@Service
public class SBIService {
    private final SBIDAO sbidao;

    public SBIService(SBIDAO sbidao) {
        this.sbidao = sbidao;
    }

    public String createAccount(String accountHolderName, double accountBalance) {
        return sbidao.createAccount(accountHolderName, accountBalance);
    }

    public String transaction(Transaction transaction) {
        return sbidao.transaction(transaction);
    }

    public String checkAccountExistenceAndDebit(String accountID, double amount) {
        return sbidao.checkAccountExistenceAndDebit(accountID, amount);
    }

    public String interBankTransaction(InterBankTransactionDTO interBankTransactionDTO) {
        return sbidao.interBankTransaction(interBankTransactionDTO);
    }
}
