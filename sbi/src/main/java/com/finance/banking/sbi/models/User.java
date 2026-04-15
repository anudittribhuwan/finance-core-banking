package com.finance.banking.sbi.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class User {
    private String accountID;
    private String accountHolderName;
    private double accountBalance;
    private String bank;
}
