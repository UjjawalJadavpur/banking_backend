package com.example.banking_backend.service;

import com.example.banking_backend.dto.TransactionRequest;
import com.example.banking_backend.dto.TransferRequest;
import com.example.banking_backend.entity.Account;
import com.example.banking_backend.entity.Transaction;
import com.example.banking_backend.repository.AccountRepository;
import com.example.banking_backend.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    public Transaction deposit(TransactionRequest request) {
        Account account = accountRepository.findById(request.getAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setBalance(account.getBalance().add(request.getAmount()));
        accountRepository.save(account);

        Transaction transaction = Transaction.builder()
                .account(account)
                .type("DEPOSIT")
                .amount(request.getAmount())
                .description(request.getDescription())
                .build();

        return transactionRepository.save(transaction);
    }

    public Transaction withdraw(TransactionRequest request) {
        Account account = accountRepository.findById(request.getAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        account.setBalance(account.getBalance().subtract(request.getAmount()));
        accountRepository.save(account);

        Transaction transaction = Transaction.builder()
                .account(account)
                .type("WITHDRAW")
                .amount(request.getAmount())
                .description(request.getDescription())
                .build();

        return transactionRepository.save(transaction);
    }

    public void transfer(TransferRequest request) {
        Account from = accountRepository.findById(request.getFromAccountId())
                .orElseThrow(() -> new RuntimeException("Source account not found"));
        Account to = accountRepository.findById(request.getToAccountId())
                .orElseThrow(() -> new RuntimeException("Target account not found"));

        if (from.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        // Debit
        from.setBalance(from.getBalance().subtract(request.getAmount()));
        accountRepository.save(from);

        // Credit
        to.setBalance(to.getBalance().add(request.getAmount()));
        accountRepository.save(to);

        // Save transactions
        transactionRepository.save(Transaction.builder()
                .account(from)
                .type("TRANSFER_OUT")
                .amount(request.getAmount())
                .description(request.getDescription())
                .build());

        transactionRepository.save(Transaction.builder()
                .account(to)
                .type("TRANSFER_IN")
                .amount(request.getAmount())
                .description(request.getDescription())
                .build());
    }
}
