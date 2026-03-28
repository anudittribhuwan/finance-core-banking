package com.finance.banking.sbi.dao;

import com.finance.banking.sbi.models.Transaction;
import com.finance.banking.sbi.models.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.util.List;
import java.util.Map;

@Repository
@Slf4j
public class SBIDAO {

    private final JdbcTemplate jdbcTemplate;

    public SBIDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String createAccount(String accountHolderName, double accountBalance) {
        SecureRandom secureRandom = new SecureRandom();
        int generateUniqueID = 100000 + secureRandom.nextInt(900000);
        String uniqueID = String.valueOf(generateUniqueID);
        String selectQuery = "Select * FROM finance.\"User\" WHERE \"accountID\" = ?";
        List<User> checkForExistingAccount = jdbcTemplate.query(selectQuery, getAccountInfo(), uniqueID);
        if(!checkForExistingAccount.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Account already exists");
        }
        String insertQuery = "INSERT INTO finance.\"User\" (\"accountID\", \"accountHolderName\", \"accountBalance\") VALUES (?, ?, ?)";
        jdbcTemplate.update(insertQuery, uniqueID, accountHolderName, accountBalance);
        return "Account created successfully";
    }

    public String transaction(Transaction transaction) {
        String senderAccountBalanceQuery = "Select \"accountBalance\" FROM finance.\"User\" WHERE \"accountID\" = ?";
        Map<String, Object> senderAccountBalanceMap = jdbcTemplate.queryForMap(senderAccountBalanceQuery, transaction.getFrom().getAccountID());
        double senderAccountBalance = (double)senderAccountBalanceMap.get("accountBalance");
//        log.info(String.valueOf(senderAccountBalance));

        String receiverAccountBalanceQuery = "Select \"accountBalance\" FROM finance.\"User\" WHERE \"accountID\" = ?";
        Map<String, Object> receiverAccountBalanceMap = jdbcTemplate.queryForMap(receiverAccountBalanceQuery, transaction.getTo().getAccountID());
        double receiverAccountBalance = (double) receiverAccountBalanceMap.get("accountBalance");
//        log.info(String.valueOf(receiverAccountBalance));

        if(senderAccountBalance >= transaction.getAmount() && transaction.getAmount() >= 0) {
            senderAccountBalance = senderAccountBalance - transaction.getAmount();
            String updateSenderBalanceQuery = "UPDATE finance.\"User\" SET \"accountBalance\" = ? WHERE \"accountID\" = ?";
            jdbcTemplate.update(updateSenderBalanceQuery, senderAccountBalance, transaction.getFrom().getAccountID());

            receiverAccountBalance = receiverAccountBalance + transaction.getAmount();
            String updateReceiverBalanceQuery = "UPDATE finance.\"User\" SET \"accountBalance\" = ? WHERE \"accountID\" = ?";
            jdbcTemplate.update(updateReceiverBalanceQuery, receiverAccountBalance, transaction.getTo().getAccountID());
            return "Transaction successful";
        }
        else {
            return "Insufficient funds or invalid transaction amount";
        }
    }

    public static RowMapper<User> getAccountInfo() {
        return (rs, rowNum) -> {
            User user = new User();
            user.setAccountID(rs.getString("accountID"));
            user.setAccountHolderName(rs.getString("accountHolderName"));
            user.setAccountBalance(rs.getDouble("accountBalance"));
            return user;
        };
    }

}
