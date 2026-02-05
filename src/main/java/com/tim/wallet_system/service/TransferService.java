package com.tim.wallet_system.service;

import com.tim.wallet_system.dto.request.TransferRequest;
import com.tim.wallet_system.dto.respone.TransferResponse;

public interface TransferService {

    TransferResponse transfer(TransferRequest request);
}