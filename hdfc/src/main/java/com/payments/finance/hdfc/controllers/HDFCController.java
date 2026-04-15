package com.payments.finance.hdfc.controllers;

import com.payments.finance.hdfc.models.InterBankTransactionDTO;
import com.payments.finance.hdfc.models.Transaction;
import com.payments.finance.hdfc.service.HDFCService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/hdfc")
public class HDFCController {

    private final HDFCService hdfcService;

    public HDFCController(HDFCService hdfcService) {
        this.hdfcService = hdfcService;
    }

    @PostMapping("/createAccount")
    public ResponseEntity<String> createAccount(@RequestParam String accountHolderName, @RequestParam double accountBalance) {
        return ResponseEntity.ok(hdfcService.createAccount(accountHolderName, accountBalance));
    }

    @PostMapping("/transaction")
    public ResponseEntity<String> transaction(@RequestBody Transaction transaction) {
        return ResponseEntity.ok(hdfcService.transaction(transaction));
    }

    @PostMapping("/checkAccountExistenceAndDebit")
    public ResponseEntity<String> checkAccountExistenceAndDebit(@RequestParam String accountID, @RequestParam double amount) {
        return ResponseEntity.ok(hdfcService.checkAccountExistenceAndDebit(accountID, amount));
    }

    @PostMapping("/interBankTransaction")
    public ResponseEntity<String> interBankTransaction(@RequestBody InterBankTransactionDTO interBankTransactionDTO) {
        return ResponseEntity.ok(hdfcService.interBankTransaction(interBankTransactionDTO));
    }
}
