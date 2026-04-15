package com.payments.finance.hdfc.dao;

import com.payments.finance.hdfc.models.InterBankTransactionDTO;
import com.payments.finance.hdfc.models.Transaction;
import com.payments.finance.hdfc.models.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Component
public class HDFCDAO {

    private final JdbcTemplate jdbcTemplate;

    private final RestTemplate restTemplate;

    public HDFCDAO(JdbcTemplate jdbcTemplate, RestTemplate restTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.restTemplate = restTemplate;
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
        log.info(String.valueOf(senderAccountBalance));

        String receiverAccountBalanceQuery = "Select \"accountBalance\" FROM finance.\"User\" WHERE \"accountID\" = ?";
        Map<String, Object> receiverAccountBalanceMap = jdbcTemplate.queryForMap(receiverAccountBalanceQuery, transaction.getTo().getAccountID());
        double receiverAccountBalance = (double) receiverAccountBalanceMap.get("accountBalance");
        log.info(String.valueOf(receiverAccountBalance));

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

    public String checkAccountExistenceAndDebit(String accountID, double amount) {
        String selectQuery = "Select * FROM finance.\"User\" WHERE \"accountID\" = ?";
        List<User> checkForExistingAccount = jdbcTemplate.query(selectQuery, getAccountInfo(), accountID);
        if(checkForExistingAccount.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Account does not exist");
        }
        String senderAccountBalanceQuery = "Select \"accountBalance\" FROM finance.\"User\" WHERE \"accountID\" = ?";
        Map<String, Object> receiverAccountBalanceMap = jdbcTemplate.queryForMap(senderAccountBalanceQuery, accountID);
        double senderAccountBalance = (double) receiverAccountBalanceMap.get("accountBalance");
        log.info(String.valueOf(senderAccountBalance));

        if(senderAccountBalance > amount) {
            senderAccountBalance = senderAccountBalance - amount;
            String updateSenderBalanceQuery = "UPDATE finance.\"User\" SET \"accountBalance\" = ? WHERE \"accountID\" = ?";
            jdbcTemplate.update(updateSenderBalanceQuery, senderAccountBalance, accountID);
            return "Debit successful";
        }
        else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient funds");
        }
    }

    public String interBankTransaction(InterBankTransactionDTO interBankTransactionDTO) {
        String bankURL = "http://localhost:8080/sbi/checkAccountExistenceAndDebit?" + "accountID=" + interBankTransactionDTO.getSenderAccountID() + "&amount=" + interBankTransactionDTO.getTransactionAmount();
        log.info(bankURL);
        HttpHeaders httpHeaders = new HttpHeaders();
        HttpEntity<?> httpEntity = new HttpEntity<>(httpHeaders);
        ResponseEntity<String> responseEntity = restTemplate.postForEntity(bankURL, httpEntity, String.class);
        if(Objects.equals(responseEntity.getBody(), "Debit successful")) {
            String receiverAccountBalanceQuery = "Select \"accountBalance\" FROM finance.\"User\" WHERE \"accountID\" = ?";

            Map<String, Object> receiverAccountBalanceMap = jdbcTemplate.queryForMap(receiverAccountBalanceQuery, interBankTransactionDTO.getReceiverAccountID());

            double receiverAccountBalance = (double) receiverAccountBalanceMap.get("accountBalance");

            receiverAccountBalance = receiverAccountBalance + interBankTransactionDTO.getTransactionAmount();
            log.info(String.valueOf(receiverAccountBalance));

            String updateReceiverBalanceQuery = "UPDATE finance.\"User\" SET \"accountBalance\" = ? WHERE \"accountID\" = ?";

            jdbcTemplate.update(updateReceiverBalanceQuery, receiverAccountBalance, interBankTransactionDTO.getReceiverAccountID());

            return "Transaction successful";
        }
        else {
            return "Error occurred";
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
