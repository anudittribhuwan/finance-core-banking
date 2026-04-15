package com.finance.banking.sbi.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InterBankTransactionDTO {
    private String senderAccountID;
    private String receiverAccountID;
    private double transactionAmount;
}
