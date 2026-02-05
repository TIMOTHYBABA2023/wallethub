package com.tim.wallet_system.controller;

import com.tim.wallet_system.dto.request.TransferRequest;
import com.tim.wallet_system.dto.respone.ApiResponse;
import com.tim.wallet_system.dto.respone.TransferResponse;
import com.tim.wallet_system.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Transfers", description = "Wallet-to-wallet transfer endpoints")
@SecurityRequirement(name = "bearerAuth")
public class TransferController {
    
    private final TransferService transferService;

    @PostMapping
    @Operation(
        summary = "Transfer between wallets",
        description = "Transfers funds from one wallet to another atomically. Uses idempotency key to prevent duplicate transfers."
    )
    public ResponseEntity<ApiResponse<TransferResponse>> transfer(@Valid @RequestBody TransferRequest request) {
        log.info("Transfer request received");
        TransferResponse response = transferService.transfer(request);
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.success("Transfer completed successfully", response));
    }
}