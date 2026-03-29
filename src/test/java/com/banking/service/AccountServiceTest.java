package com.banking.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.banking.dto.AccountBalanceResponse;
import com.banking.dto.AmountRequest;
import com.banking.dto.CreateAccountRequest;
import com.banking.entity.Account;
import com.banking.exception.AccountNotFoundException;
import com.banking.exception.InsufficientFundsException;
import com.banking.exception.InvalidAmountException;
import com.banking.repository.AccountRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    private Account existing;

    @BeforeEach
    void setUp() {
        existing = new Account("ACC1", new BigDecimal("100.00"), Instant.parse("2025-01-01T00:00:00Z"));
    }

    @Test
    void createAccount_persistsAndReturns() {
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        var result = accountService.createAccount(new CreateAccountRequest("ACC1", new BigDecimal("50.00")));

        assertThat(result.accountNumber()).isEqualTo("ACC1");
        assertThat(result.balance()).isEqualByComparingTo("50.00");
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void deposit_addsAmount() {
        when(accountRepository.findByAccountNumber("ACC1")).thenReturn(Optional.of(existing));
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        var result = accountService.deposit("ACC1", new AmountRequest(new BigDecimal("25.00")));

        assertThat(result.balance()).isEqualByComparingTo("125.00");
    }

    @Test
    void withdraw_insufficient_throws() {
        when(accountRepository.findByAccountNumber("ACC1")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> accountService.withdraw("ACC1", new AmountRequest(new BigDecimal("200.00"))))
                .isInstanceOf(InsufficientFundsException.class);
    }

    @Test
    void withdraw_sufficient_decreases() {
        when(accountRepository.findByAccountNumber("ACC1")).thenReturn(Optional.of(existing));
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));

        var result = accountService.withdraw("ACC1", new AmountRequest(new BigDecimal("40.00")));

        assertThat(result.balance()).isEqualByComparingTo("60.00");
    }

    @Test
    void getAccount_notFound() {
        when(accountRepository.findByAccountNumber("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.getAccount("missing")).isInstanceOf(AccountNotFoundException.class);
    }

    @Test
    void deposit_invalidAmount() {
        assertThatThrownBy(() -> accountService.deposit("ACC1", new AmountRequest(new BigDecimal("-1"))))
                .isInstanceOf(InvalidAmountException.class);
    }

    @Test
    void getAccount_returnsBalance() {
        when(accountRepository.findByAccountNumber("ACC1")).thenReturn(Optional.of(existing));

        AccountBalanceResponse r = accountService.getAccount("ACC1");

        assertThat(r.balance()).isEqualByComparingTo("100.00");
        assertThat(r.accountNumber()).isEqualTo("ACC1");
    }
}
