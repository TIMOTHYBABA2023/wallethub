package com.tim.wallet_system.dto.respone;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Authentication response with JWT token")
public class LoginResponse {
    
    @Schema(description = "JWT access token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String token;
    
    @Schema(description = "Token type", example = "Bearer")
    private String type;
    
    @Schema(description = "User ID", example = "1")
    private Long userId;
    
    @Schema(description = "User email", example = "sender@example.com")
    private String email;
    
    @Schema(description = "User name", example = "John Doe")
    private String name;
}