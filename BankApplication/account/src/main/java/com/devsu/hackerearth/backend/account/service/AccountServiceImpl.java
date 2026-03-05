package com.devsu.hackerearth.backend.account.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.devsu.hackerearth.backend.account.exception.ResourceNotFoundException;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialAccountDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;

@Service
public class AccountServiceImpl implements AccountService {

	private final AccountRepository accountRepository;

	public AccountServiceImpl(AccountRepository accountRepository) {
		this.accountRepository = accountRepository;
	}

    @Override
    public List<AccountDto> getAll() {
        // Get all accounts
		return accountRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public AccountDto getById(Long id) {
        // Get accounts by id
		Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: "+ id));
        return mapToDto(account);
    }

    @Override
    public AccountDto create(AccountDto accountDto) {
        // Create account
        Account account = mapToEntity(accountDto);
        Account saved = accountRepository.save(account);
		return mapToDto(saved);
    }

    @Override
    public AccountDto update(AccountDto accountDto) {
        // Update account
        Account account = accountRepository.findById(accountDto.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
		account.setNumber(accountDto.getNumber());
        account.setType(accountDto.getType());
        account.setInitialAmount(accountDto.getInitialAmount());
        account.setActive(accountDto.isActive());
        account.setClientId(account.getClientId());

        Account updated = accountRepository.save(account);
        
        return mapToDto(updated);
    }

    @Override
    public AccountDto partialUpdate(Long id, PartialAccountDto partialAccountDto) {
        // Partial update account
		Account account = accountRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: "+ id));
		
        account.setActive(partialAccountDto.isActive());
        return mapToDto(accountRepository.save(account));
    }

    @Override
    public void deleteById(Long id) {
        // Delete account
        if (!accountRepository.existsById(id)) {
            throw new ResourceNotFoundException("Account not found with id: "+ id);
        }
    }

    private AccountDto mapToDto(Account account){
        return new AccountDto(
            account.getId(),
            account.getNumber(),
            account.getType(),
            account.getInitialAmount(),
            account.isActive(),
            account.getClientId()

        );
    }
    private Account mapToEntity(AccountDto dto){
        Account account = new Account();
        account.setNumber(dto.getNumber());
        account.setType(dto.getType());
        account.setInitialAmount(dto.getInitialAmount());
        account.setActive(dto.isActive());
        account.setClientId(dto.getClientId());
        return account;
    }
    
}
