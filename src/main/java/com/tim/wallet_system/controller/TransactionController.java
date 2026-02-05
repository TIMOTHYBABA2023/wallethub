package com.tim.wallet_system.controller;

import com.tim.wallet_system.dto.request.TransactionRequest;
import com.tim.wallet_system.dto.respone.ApiResponse;
import com.tim.wallet_system.dto.respone.PagedResponse;
import com.tim.wallet_system.dto.respone.TransactionResponse;
import com.tim.wallet_system.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Transactions", description = "Transaction management endpoints (credit/debit)")
@SecurityRequirement(name = "bearerAuth")
public class TransactionController {
    
    private final TransactionService transactionService;

    @PostMapping
    @Operation(
        summary = "Create a transaction",
        description = "Credits or debits a wallet. Uses idempotency key to prevent duplicate transactions."
    )
    public ResponseEntity<ApiResponse<TransactionResponse>> processTransaction(
        @Valid @RequestBody TransactionRequest request
    ) {
        log.info("Transaction request received");
        TransactionResponse response = transactionService.processTransaction(request);
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success("Transaction processed successfully", response));
    }

    @GetMapping("/wallet/{walletId}")
    @Operation(
        summary = "Get wallet transactions",
        description = "Retrieves all transactions for a specific wallet with pagination"
    )
    public ResponseEntity<ApiResponse<PagedResponse<TransactionResponse>>> getWalletTransactions(
        @Parameter(description = "Wallet ID") @PathVariable Long walletId,
        @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") int page,
        @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size
    ) {
        log.info("Get transactions request received for wallet ID: {}", walletId);
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        PagedResponse<TransactionResponse> response = transactionService.getTransactionsByWalletId(walletId, pageable);
        return ResponseEntity.ok(ApiResponse.success("Transactions retrieved successfully", response));
    }
}