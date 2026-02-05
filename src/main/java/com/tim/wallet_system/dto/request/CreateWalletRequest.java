package com.tim.wallet_system.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to create a new wallet")
public class CreateWalletRequest {
    
    @NotNull(message = "User ID is required")
    @Schema(description = "ID of the user who owns the wallet", example = "1", required = true)
    private Long userId;
}