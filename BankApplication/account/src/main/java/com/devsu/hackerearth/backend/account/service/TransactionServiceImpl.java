package com.devsu.hackerearth.backend.account.service;

import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import org.hibernate.annotations.common.util.impl.LoggerFactory;
import org.springframework.stereotype.Service;

import com.devsu.hackerearth.backend.account.exception.InsufficientBalanceException;
import com.devsu.hackerearth.backend.account.exception.ResourceNotFoundException;
import com.devsu.hackerearth.backend.account.integration.ClientIntegrationService;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.BankStatementDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;
import com.devsu.hackerearth.backend.account.repository.TransactionRepository;

@Service
public class TransactionServiceImpl implements TransactionService {



	private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final ClientIntegrationService clientIntegrationService;

	public TransactionServiceImpl(TransactionRepository transactionRepository,
                AccountRepository accountRepository,
                ClientIntegrationService clientIntegrationService
    ) {
		this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.clientIntegrationService = clientIntegrationService;
	}

    @Override
    public List<TransactionDto> getAll() {
        // Get all transactions
		return transactionRepository.findAll()
                    .stream()
                    .map(this::mapToDto)
                    .collect(Collectors.toList());
    }

    @Override
    public TransactionDto getById(Long id) {
        // Get transactions by id
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: "+ id));
                
		return mapToDto(transaction);
    }

    @Override
    public TransactionDto create(TransactionDto transactionDto) {
        // Create transaction
        if(transactionDto.getAmount() == 0){
            throw new IllegalArgumentException("Transaction ammount must to be different from zero");
        }

        Account account = accountRepository.findById(transactionDto.getAccountId())
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: "+ transactionDto.getId()));
		
        if (!account.isActive()) {
            throw new IllegalStateException("Account is inactive");
        }

        double lastBalance = transactionRepository.findTopByAccount_IdOrderByDateDesc(account.getId()) != null
                                ? transactionRepository.findTopByAccount_IdOrderByDateDesc(account.getId()).getBalance()
                                : account.getInitialAmount();
        
        double newBalance = lastBalance + transactionDto.getAmount();

        if(newBalance < 0){
            throw new InsufficientBalanceException("Saldo no disponible");
        }

        Transaction transaction = buildTransaction(transactionDto, account, newBalance);

        Transaction saved = transactionRepository.save(transaction);        
        
        return mapToDto(saved);
    }

    @Override
    public List<BankStatementDto> getAllByAccountClientIdAndDateBetween(Long clientId, Date dateTransactionStart,
            Date dateTransactionEnd) {
        // Report
        CompletableFuture<String> clientNameFuture = clientIntegrationService
                    .getClientNameAsynchonously(clientId);

        List<Transaction> transactions = transactionRepository.findByAccount_ClientAndDateBetween(clientId, dateTransactionStart, dateTransactionEnd);
		
        String clientName = clientNameFuture
                .exceptionally(ex -> {
                    System.err.println("Error retrieving client name" + ex.getMessage());
                    return "Cliente desconocido";
                }).join();
        
        return transactions.stream()
                            .map((Transaction t) -> new BankStatementDto(
                                t.getDate(), 
                                t.getAccount().getNumber(), 
                                t.getAccount().getType(), 
                                clientName,
                                t.getAccount().getInitialAmount(), 
                                t.getAccount().isActive(), 
                                t.getType(), 
                                t.getAmount(), 
                                t.getBalance()))
                                .collect(Collectors.toList());
    }

    @Override
    public TransactionDto getLastByAccountId(Long accountId) {
        // If you need it

        Transaction transaction = transactionRepository.findTopByAccount_IdOrderByDateDesc(accountId);

        if (transaction == null) {
            throw new ResourceNotFoundException("No transactions found for account id: "+ accountId);
            
        }
		return mapToDto(transaction);
    }

    private Transaction buildTransaction(TransactionDto dto, Account Account, double newBalance){
        Transaction transaction = new Transaction();

        transaction.setDate(dto.getDate() != null ? dto.getDate() : new Date());
        transaction.setType(dto.getType());
        transaction.setAmount(dto.getAmount());
        transaction.setBalance(newBalance);
        transaction.setAccount(Account);

        return transaction;
    }

    private TransactionDto mapToDto(Transaction t){

        return new TransactionDto(
            t.getId(),
            t.getDate(), 
            t.getType(), 
            t.getAmount(), 
            t.getBalance(), 
            t.getAccount().getId());
    }
    
}
