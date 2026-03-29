package com.banking.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(Long id, String accountNumber, BigDecimal balance, Instant createdAt) {}
