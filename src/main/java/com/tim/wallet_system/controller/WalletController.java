package com.tim.wallet_system.controller;

import com.tim.wallet_system.dto.request.CreateWalletRequest;
import com.tim.wallet_system.dto.respone.ApiResponse;
import com.tim.wallet_system.dto.respone.PagedResponse;
import com.tim.wallet_system.dto.respone.WalletResponse;
import com.tim.wallet_system.service.WalletService;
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
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Wallets", description = "Wallet management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class WalletController {
    
    private final WalletService walletService;

    @PostMapping
    @Operation(summary = "Create a new wallet", description = "Creates a new wallet for a user")
    public ResponseEntity<ApiResponse<WalletResponse>> createWallet(@Valid @RequestBody CreateWalletRequest request) {
        log.info("Create wallet request received");
        WalletResponse response = walletService.createWallet(request);
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success("Wallet created successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get wallet details", description = "Retrieves wallet information by ID")
    public ResponseEntity<ApiResponse<WalletResponse>> getWallet(
        @Parameter(description = "Wallet ID") @PathVariable Long id
    ) {
        log.info("Get wallet request received for ID: {}", id);
        WalletResponse response = walletService.getWalletById(id);
        return ResponseEntity.ok(ApiResponse.success("Wallet retrieved successfully", response));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get user wallets", description = "Retrieves all wallets for a specific user with pagination")
    public ResponseEntity<ApiResponse<PagedResponse<WalletResponse>>> getUserWallets(
        @Parameter(description = "User ID") @PathVariable Long userId,
        @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") int page,
        @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size
    ) {
        log.info("Get wallets request received for user ID: {}", userId);
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        PagedResponse<WalletResponse> response = walletService.getWalletsByUserId(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success("Wallets retrieved successfully", response));
    }
}