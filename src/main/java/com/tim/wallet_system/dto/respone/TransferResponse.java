package com.tim.wallet_system.dto.respone;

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
@Schema(description = "Transfer operation response")
public class TransferResponse {
    
    @Schema(description = "Source transaction ID", example = "1")
    private Long sourceTransactionId;
    
    @Schema(description = "Destination transaction ID", example = "2")
    private Long destinationTransactionId;
    
    @Schema(description = "Source wallet ID", example = "1")
    private Long sourceWalletId;
    
    @Schema(description = "Destination wallet ID", example = "2")
    private Long destinationWalletId;
    
    @Schema(description = "Transfer amount in Naira", example = "500.00")
    private BigDecimal amount;
    
    @Schema(description = "Transfer description", example = "Payment for services")
    private String description;
    
    @Schema(description = "Transfer timestamp", example = "2025-02-04T10:30:00")
    private LocalDateTime createdAt;
}