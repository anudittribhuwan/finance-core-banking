package com.payments.finance.hdfc.service;

import com.payments.finance.hdfc.dao.HDFCDAO;
import com.payments.finance.hdfc.models.InterBankTransactionDTO;
import com.payments.finance.hdfc.models.Transaction;
import org.springframework.stereotype.Service;

@Service
public class HDFCService {

    private final HDFCDAO hdfcdao;

    public HDFCService(HDFCDAO hdfcdao) {
        this.hdfcdao = hdfcdao;
    }

    public String createAccount(String accountHolderName, double accountBalance) {
        return hdfcdao.createAccount(accountHolderName, accountBalance);
    }

    public String transaction(Transaction transaction) {
        return hdfcdao.transaction(transaction);
    }

    public String checkAccountExistenceAndDebit(String accountID, double amount) {
        return hdfcdao.checkAccountExistenceAndDebit(accountID, amount);
    }

    public String interBankTransaction(InterBankTransactionDTO interBankTransactionDTO) {
        return hdfcdao.interBankTransaction(interBankTransactionDTO);
    }
}
