package com.example.banking_backend.service;

import com.example.banking_backend.dto.CreateAccountRequest;
import com.example.banking_backend.entity.Account;
import com.example.banking_backend.entity.User;
import com.example.banking_backend.repository.AccountRepository;
import com.example.banking_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public Account createAccount(CreateAccountRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Account account = Account.builder()
                .accountNumber(UUID.randomUUID().toString())
                .balance(BigDecimal.ZERO)
                .type(request.getType())
                .user(user)
                .build();

        return accountRepository.save(account);
    }

    public Account getAccount(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }
}
