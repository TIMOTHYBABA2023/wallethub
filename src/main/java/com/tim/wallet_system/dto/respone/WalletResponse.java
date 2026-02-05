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
@Schema(description = "Wallet information response")
public class WalletResponse {
    
    @Schema(description = "Wallet ID", example = "1")
    private Long id;
    
    @Schema(description = "Owner user ID", example = "1")
    private Long userId;
    
    @Schema(description = "Owner name", example = "John Doe")
    private String ownerName;
    
    @Schema(description = "Current balance in Naira", example = "5000.00")
    private BigDecimal balance;
    
    @Schema(description = "Currency code", example = "NGN")
    private String currency;
    
    @Schema(description = "Creation timestamp", example = "2025-02-04T10:30:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "Last update timestamp", example = "2025-02-04T15:45:00")
    private LocalDateTime updatedAt;
}