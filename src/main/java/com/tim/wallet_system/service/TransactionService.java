package com.tim.wallet_system.service;

import com.tim.wallet_system.dto.request.TransactionRequest;
import com.tim.wallet_system.dto.respone.PagedResponse;
import com.tim.wallet_system.dto.respone.TransactionResponse;
import org.springframework.data.domain.Pageable;

public interface TransactionService {

    TransactionResponse processTransaction(TransactionRequest request);

    PagedResponse<TransactionResponse> getTransactionsByWalletId(Long walletId, Pageable pageable);
}