package com.tim.wallet_system.service.serviceImpl;

import com.tim.wallet_system.dto.request.TransactionRequest;
import com.tim.wallet_system.dto.respone.PagedResponse;
import com.tim.wallet_system.dto.respone.TransactionResponse;
import com.tim.wallet_system.entity.Transaction;
import com.tim.wallet_system.entity.Wallet;
import com.tim.wallet_system.enums.TransactionType;
import com.tim.wallet_system.exception.DuplicateTransactionException;
import com.tim.wallet_system.exception.InsufficientBalanceException;
import com.tim.wallet_system.exception.InvalidTransactionException;
import com.tim.wallet_system.exception.ResourceNotFoundException;
import com.tim.wallet_system.repository.TransactionRepository;
import com.tim.wallet_system.repository.WalletRepository;
import com.tim.wallet_system.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements TransactionService {
    
    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;
    private final AuditService auditService;

    @Override
    @Transactional
    public TransactionResponse processTransaction(TransactionRequest request) {
        log.info("Processing {} transaction for wallet ID: {}, amount: {}, idempotency key: {}",
            request.getType(), request.getWalletId(), request.getAmount(), request.getIdempotencyKey());
        
        // Check for duplicate transaction using idempotency key
        if (transactionRepository.existsByIdempotencyKey(request.getIdempotencyKey())) {
            log.warn("Duplicate transaction detected with idempotency key: {}", request.getIdempotencyKey());
            Transaction existingTransaction = transactionRepository.findByIdempotencyKey(request.getIdempotencyKey())
                .orElseThrow(() -> new DuplicateTransactionException("Transaction already processed"));
            return mapToResponse(existingTransaction);
        }
        
        // Validate amount
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Amount must be greater than zero");
        }
        
        // Get wallet with pessimistic lock
        Wallet wallet = walletRepository.findByIdWithLock(request.getWalletId())
            .orElseThrow(() -> new ResourceNotFoundException("Wallet not found with ID: " + request.getWalletId()));
        
        // Process based on transaction type
        if (request.getType() == TransactionType.CREDIT) {
            wallet.credit(request.getAmount());
            log.info("Credited wallet {} with amount: {}", wallet.getId(), request.getAmount());
        } else if (request.getType() == TransactionType.DEBIT) {
            try {
                wallet.debit(request.getAmount());
                log.info("Debited wallet {} with amount: {}", wallet.getId(), request.getAmount());
            } catch (IllegalArgumentException e) {
                throw new InsufficientBalanceException("Insufficient balance for debit transaction");
            }
        } else {
            throw new InvalidTransactionException("Invalid transaction type. Use CREDIT or DEBIT");
        }
        
        // Save updated wallet
        walletRepository.save(wallet);
        
        // Create transaction record
        Transaction transaction = Transaction.builder()
            .wallet(wallet)
            .amount(request.getAmount())
            .type(request.getType())
            .idempotencyKey(request.getIdempotencyKey())
            .description(request.getDescription())
            .build();
        
        transaction = transactionRepository.save(transaction);
        log.info("Transaction saved with ID: {}", transaction.getId());
        
        // Audit log
        auditService.logAction("TRANSACTION", transaction.getId(), request.getType().toString(),
            wallet.getUser().getId(),
            String.format("%s of %.2f NGN on wallet %d", request.getType(), request.getAmount(), wallet.getId()));
        
        return mapToResponse(transaction);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<TransactionResponse> getTransactionsByWalletId(Long walletId, Pageable pageable) {
        log.debug("Fetching transactions for wallet ID: {}", walletId);
        
        // Verify wallet exists
        walletRepository.findById(walletId)
            .orElseThrow(() -> new ResourceNotFoundException("Wallet not found with ID: " + walletId));
        
        Page<Transaction> transactionsPage = transactionRepository.findByWalletId(walletId, pageable);
        
        return PagedResponse.<TransactionResponse>builder()
            .content(transactionsPage.getContent().stream().map(this::mapToResponse).toList())
            .pageNumber(transactionsPage.getNumber())
            .pageSize(transactionsPage.getSize())
            .totalElements(transactionsPage.getTotalElements())
            .totalPages(transactionsPage.getTotalPages())
            .last(transactionsPage.isLast())
            .first(transactionsPage.isFirst())
            .build();
    }

    private TransactionResponse mapToResponse(Transaction transaction) {
        return TransactionResponse.builder()
            .id(transaction.getId())
            .walletId(transaction.getWallet().getId())
            .amount(transaction.getAmount())
            .type(transaction.getType())
            .idempotencyKey(transaction.getIdempotencyKey())
            .description(transaction.getDescription())
            .referenceId(transaction.getReferenceId())
            .createdAt(transaction.getCreatedAt())
            .build();
    }
}