package com.tim.wallet_system.service.serviceImpl;

import com.tim.wallet_system.dto.request.TransferRequest;
import com.tim.wallet_system.dto.respone.TransferResponse;
import com.tim.wallet_system.entity.Transaction;
import com.tim.wallet_system.entity.Wallet;
import com.tim.wallet_system.enums.TransactionType;
import com.tim.wallet_system.exception.DuplicateTransactionException;
import com.tim.wallet_system.exception.InsufficientBalanceException;
import com.tim.wallet_system.exception.InvalidTransactionException;
import com.tim.wallet_system.exception.ResourceNotFoundException;
import com.tim.wallet_system.repository.TransactionRepository;
import com.tim.wallet_system.repository.WalletRepository;
import com.tim.wallet_system.service.TransferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransferServiceImpl implements TransferService {
    
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final AuditService auditService;

    @Override
    @Transactional
    public TransferResponse transfer(TransferRequest request) {
        log.info("Processing transfer from wallet {} to wallet {}, amount: {}, idempotency key: {}",
            request.getSourceWalletId(), request.getDestinationWalletId(),
            request.getAmount(), request.getIdempotencyKey());
        
        // Check for duplicate transfer using idempotency key
        if (transactionRepository.existsByIdempotencyKey(request.getIdempotencyKey())) {
            log.warn("Duplicate transfer detected with idempotency key: {}", request.getIdempotencyKey());
            throw new DuplicateTransactionException("Transfer already processed");
        }
        
        // Validate amount
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Transfer amount must be greater than zero");
        }
        
        // Validate source and destination are different
        if (request.getSourceWalletId().equals(request.getDestinationWalletId())) {
            throw new InvalidTransactionException("Source and destination wallets must be different");
        }
        
        // Lock wallets in a consistent order to prevent deadlocks
        Long firstLockId = Math.min(request.getSourceWalletId(), request.getDestinationWalletId());
        Long secondLockId = Math.max(request.getSourceWalletId(), request.getDestinationWalletId());
        
        Wallet firstWallet = walletRepository.findByIdWithLock(firstLockId)
            .orElseThrow(() -> new ResourceNotFoundException("Wallet not found with ID: " + firstLockId));
        
        Wallet secondWallet = walletRepository.findByIdWithLock(secondLockId)
            .orElseThrow(() -> new ResourceNotFoundException("Wallet not found with ID: " + secondLockId));
        
        // Identify source and destination
        Wallet sourceWallet = firstWallet.getId().equals(request.getSourceWalletId()) ? firstWallet : secondWallet;
        Wallet destinationWallet = firstWallet.getId().equals(request.getDestinationWalletId()) ? firstWallet : secondWallet;
        
        // Debit source wallet
        try {
            sourceWallet.debit(request.getAmount());
            log.info("Debited source wallet {} with amount: {}", sourceWallet.getId(), request.getAmount());
        } catch (IllegalArgumentException e) {
            throw new InsufficientBalanceException("Insufficient balance in source wallet");
        }
        
        // Credit destination wallet
        destinationWallet.credit(request.getAmount());
        log.info("Credited destination wallet {} with amount: {}", destinationWallet.getId(), request.getAmount());
        
        // Save updated wallets
        walletRepository.save(sourceWallet);
        walletRepository.save(destinationWallet);
        
        // Create debit transaction for source
        Transaction debitTransaction = Transaction.builder()
            .wallet(sourceWallet)
            .amount(request.getAmount())
            .type(TransactionType.TRANSFER_OUT)
            .idempotencyKey(request.getIdempotencyKey())
            .description(request.getDescription())
            .build();
        
        debitTransaction = transactionRepository.save(debitTransaction);
        
        // Create credit transaction for destination
        Transaction creditTransaction = Transaction.builder()
            .wallet(destinationWallet)
            .amount(request.getAmount())
            .type(TransactionType.TRANSFER_IN)
            .idempotencyKey(request.getIdempotencyKey() + "_CREDIT")
            .description(request.getDescription())
            .referenceId(debitTransaction.getId())
            .build();
        
        creditTransaction = transactionRepository.save(creditTransaction);
        
        // Update debit transaction with reference
        debitTransaction.setReferenceId(creditTransaction.getId());
        transactionRepository.save(debitTransaction);
        
        log.info("Transfer completed successfully. Debit transaction ID: {}, Credit transaction ID: {}",
            debitTransaction.getId(), creditTransaction.getId());
        
        // Audit log
        auditService.logAction("TRANSFER", debitTransaction.getId(), "TRANSFER",
            sourceWallet.getUser().getId(),
            String.format("Transfer of %.2f NGN from wallet %d to wallet %d",
                request.getAmount(), sourceWallet.getId(), destinationWallet.getId()));
        
        return TransferResponse.builder()
            .sourceTransactionId(debitTransaction.getId())
            .destinationTransactionId(creditTransaction.getId())
            .sourceWalletId(sourceWallet.getId())
            .destinationWalletId(destinationWallet.getId())
            .amount(request.getAmount())
            .description(request.getDescription())
            .createdAt(debitTransaction.getCreatedAt())
            .build();
    }
}