package com.devsu.hackerearth.backend.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Date;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;
import com.devsu.hackerearth.backend.account.repository.TransactionRepository;

@SpringBootTest
@AutoConfigureMockMvc
public class TransactionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;
    
    private Account account;

    @Test
    void createAndRetrieveTransactionIntegrationTest() throws Exception {
       
        Transaction transaction = new Transaction();
        transaction.setAmount(50.0);
        transaction.setBalance(150.0);
        transaction.setType("deposit");
        transaction.setDate(new Date());
        transaction.setAccount(account);
        transactionRepository.save(transaction);


        Transaction saved = transactionRepository.findById(transaction.getId()).orElse(null);
        assertNotNull(saved);
        assertEquals("deposit", saved.getType());
        assertEquals(50.0, saved.getAmount());


    }
}
