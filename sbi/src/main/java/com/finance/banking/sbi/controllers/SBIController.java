package com.finance.banking.sbi.controllers;

import com.finance.banking.sbi.models.InterBankTransactionDTO;
import com.finance.banking.sbi.models.Transaction;
import com.finance.banking.sbi.service.SBIService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sbi")
public class SBIController {
    private final SBIService sbiService;

    public SBIController(SBIService sbiService) {
        this.sbiService = sbiService;
    }

    @PostMapping("/createAccount")
    public ResponseEntity<String> createAccount(@RequestParam String accountHolderName, @RequestParam double accountBalance) {
        return ResponseEntity.ok(sbiService.createAccount(accountHolderName, accountBalance));
    }

    @PostMapping("/transaction")
    public ResponseEntity<String> transaction(@RequestBody Transaction transaction) {
        return ResponseEntity.ok(sbiService.transaction(transaction));
    }

    @PostMapping("/checkAccountExistenceAndDebit")
    public ResponseEntity<String> checkAccountExistenceAndDebit(@RequestParam String accountID, @RequestParam double amount) {
        return ResponseEntity.ok(sbiService.checkAccountExistenceAndDebit(accountID, amount));
    }

    @PostMapping("/interBankTransaction")
    public ResponseEntity<String> interBankTransaction(@RequestBody InterBankTransactionDTO interBankTransactionDTO) {
        return ResponseEntity.ok(sbiService.interBankTransaction(interBankTransactionDTO));
    }
}
