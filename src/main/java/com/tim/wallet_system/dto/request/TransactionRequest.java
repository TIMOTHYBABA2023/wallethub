package com.tim.wallet_system.dto.request;

import com.tim.wallet_system.enums.TransactionType;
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
@Schema(description = "Request to create a transaction (credit or debit)")
public class TransactionRequest {
    
    @NotNull(message = "Wallet ID is required")
    @Schema(description = "ID of the wallet to transact on", example = "1", required = true)
    private Long walletId;
    
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Schema(description = "Transaction amount in Naira", example = "1000.00", required = true)
    private BigDecimal amount;
    
    @NotNull(message = "Transaction type is required")
    @Schema(description = "Type of transaction", example = "CREDIT", required = true, allowableValues = {"CREDIT", "DEBIT"})
    private TransactionType type;
    
    @NotBlank(message = "Idempotency key is required")
    @Schema(description = "Unique key to prevent duplicate transactions", example = "txn_123456", required = true)
    private String idempotencyKey;
    
    @Schema(description = "Optional description of the transaction", example = "Salary payment")
    private String description;
}