package com.tradechainlab.services;

import com.tradechainlab.dto.DepositRequestDto;
import com.tradechainlab.models.DepositRequest;
import java.util.List;

public interface DepositService {

    DepositRequest createDepositRequest(Long userId, DepositRequestDto dto);

    boolean confirmDeposit(String token);

    List<DepositRequest> getUserDeposits(Long userId);

    List<DepositRequest> getPendingDeposits(Long userId);

    List<DepositRequest> getConfirmedDepositsByCurrency(Long userId, Long currencyId);

    void cancelDepositRequest(Long requestId, Long userId);

    int expireOldPendingRequests(int hours);
}