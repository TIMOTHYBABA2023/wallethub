package com.tim.wallet_system.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to transfer funds between wallets")
public class TransferRequest {
    
    @NotNull(message = "Source wallet ID is required")
    @Schema(description = "ID of the wallet to debit from", example = "1", required = true)
    private Long sourceWalletId;
    
    @NotNull(message = "Destination wallet ID is required")
    @Schema(description = "ID of the wallet to credit to", example = "2", required = true)
    private Long destinationWalletId;
    
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Schema(description = "Transfer amount in Naira", example = "500.00", required = true)
    private BigDecimal amount;
    
    @NotBlank(message = "Idempotency key is required")
    @Schema(description = "Unique key to prevent duplicate transfers", example = "transfer_123456", required = true)
    private String idempotencyKey;
    
    @Schema(description = "Optional description of the transfer", example = "Payment for services")
    private String description;
}