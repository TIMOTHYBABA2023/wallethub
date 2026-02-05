package com.tim.wallet_system.service;

import com.tim.wallet_system.dto.request.CreateWalletRequest;
import com.tim.wallet_system.dto.respone.PagedResponse;
import com.tim.wallet_system.dto.respone.WalletResponse;
import com.tim.wallet_system.service.serviceImpl.WalletServiceImpl;
import org.springframework.data.domain.Pageable;

public interface WalletService {

    WalletResponse createWallet(CreateWalletRequest request);

    WalletResponse getWalletById(Long id);

    PagedResponse<WalletResponse> getWalletsByUserId(Long userId, Pageable pageable);
}