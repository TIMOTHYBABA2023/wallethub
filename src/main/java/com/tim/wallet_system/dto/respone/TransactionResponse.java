package com.tim.wallet_system.dto.respone;

import com.tim.wallet_system.enums.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Transaction information response")
public class TransactionResponse {
    
    @Schema(description = "Transaction ID", example = "1")
    private Long id;
    
    @Schema(description = "Wallet ID", example = "1")
    private Long walletId;
    
    @Schema(description = "Transaction amount in Naira", example = "1000.00")
    private BigDecimal amount;
    
    @Schema(description = "Transaction type", example = "CREDIT")
    private TransactionType type;
    
    @Schema(description = "Idempotency key", example = "txn_123456")
    private String idempotencyKey;
    
    @Schema(description = "Transaction description", example = "Salary payment")
    private String description;
    
    @Schema(description = "Reference transaction ID (for transfers)", example = "2")
    private Long referenceId;
    
    @Schema(description = "Transaction timestamp", example = "2025-02-04T10:30:00")
    private LocalDateTime createdAt;
}