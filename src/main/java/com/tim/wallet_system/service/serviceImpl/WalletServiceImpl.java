package com.tim.wallet_system.service.serviceImpl;

import com.tim.wallet_system.dto.request.CreateWalletRequest;
import com.tim.wallet_system.dto.respone.PagedResponse;
import com.tim.wallet_system.dto.respone.WalletResponse;
import com.tim.wallet_system.entity.User;
import com.tim.wallet_system.entity.Wallet;
import com.tim.wallet_system.exception.ResourceNotFoundException;
import com.tim.wallet_system.repository.UserRepository;
import com.tim.wallet_system.repository.WalletRepository;
import com.tim.wallet_system.service.WalletService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class WalletServiceImpl implements WalletService {
    
    private final WalletRepository walletRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    @Override
    @Transactional
    public WalletResponse createWallet(CreateWalletRequest request) {
        log.info("Creating wallet for user ID: {}", request.getUserId());
        
        User user = userRepository.findById(request.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + request.getUserId()));
        
        Wallet wallet = Wallet.builder()
            .user(user)
            .balance(BigDecimal.ZERO)
            .currency("NGN")
            .build();
        
        wallet = walletRepository.save(wallet);
        log.info("Wallet created successfully with ID: {}", wallet.getId());
        
        // Audit log
        auditService.logAction("WALLET", wallet.getId(), "CREATE", user.getId(),
            String.format("Wallet created for user %s", user.getEmail()));
        
        return mapToResponse(wallet);
    }

    @Override
    @Transactional(readOnly = true)
    public WalletResponse getWalletById(Long id) {
        log.debug("Fetching wallet with ID: {}", id);
        
        Wallet wallet = walletRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Wallet not found with ID: " + id));
        
        return mapToResponse(wallet);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<WalletResponse> getWalletsByUserId(Long userId, Pageable pageable) {
        log.debug("Fetching wallets for user ID: {}", userId);
        
        Page<Wallet> walletsPage = walletRepository.findByUserId(userId, pageable);
        
        return PagedResponse.<WalletResponse>builder()
            .content(walletsPage.getContent().stream().map(this::mapToResponse).toList())
            .pageNumber(walletsPage.getNumber())
            .pageSize(walletsPage.getSize())
            .totalElements(walletsPage.getTotalElements())
            .totalPages(walletsPage.getTotalPages())
            .last(walletsPage.isLast())
            .first(walletsPage.isFirst())
            .build();
    }

    private WalletResponse mapToResponse(Wallet wallet) {
        return WalletResponse.builder()
            .id(wallet.getId())
            .userId(wallet.getUser().getId())
            .ownerName(wallet.getUser().getName())
            .balance(wallet.getBalance())
            .currency(wallet.getCurrency())
            .createdAt(wallet.getCreatedAt())
            .updatedAt(wallet.getUpdatedAt())
            .build();
    }
}