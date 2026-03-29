package com.banking.service;

import com.banking.dto.AccountBalanceResponse;
import com.banking.dto.AccountResponse;
import com.banking.dto.AmountRequest;
import com.banking.dto.CreateAccountRequest;
import com.banking.entity.Account;
import com.banking.exception.AccountNotFoundException;
import com.banking.exception.InsufficientFundsException;
import com.banking.exception.InvalidAmountException;
import com.banking.repository.AccountRepository;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {
        BigDecimal initial = request.initialDeposit();
        if (initial.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidAmountException("initialDeposit must be greater than or equal to 0");
        }
        Instant now = Instant.now();
        Account account = new Account(request.accountNumber().trim(), initial, now);
        account = accountRepository.save(account);
        return toResponse(account);
    }

    @Transactional
    public AccountResponse deposit(String accountNumber, AmountRequest amountRequest) {
        BigDecimal amount = amountRequest.amount();
        validatePositiveAmount(amount);
        Account account = loadAccount(accountNumber);
        account.setBalance(account.getBalance().add(amount));
        return toResponse(accountRepository.save(account));
    }

    @Transactional
    public AccountResponse withdraw(String accountNumber, AmountRequest amountRequest) {
        BigDecimal amount = amountRequest.amount();
        validatePositiveAmount(amount);
        Account account = loadAccount(accountNumber);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException();
        }
        account.setBalance(account.getBalance().subtract(amount));
        return toResponse(accountRepository.save(account));
    }

    @Transactional(readOnly = true)
    public AccountBalanceResponse getAccount(String accountNumber) {
        Account account = loadAccount(accountNumber);
        return new AccountBalanceResponse(account.getAccountNumber(), account.getBalance());
    }

    private static void validatePositiveAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("amount must be positive");
        }
    }

    private Account loadAccount(String accountNumber) {
        return accountRepository
                .findByAccountNumber(accountNumber.trim())
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }

    private static AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getId(), account.getAccountNumber(), account.getBalance(), account.getCreatedAt());
    }
}
