package com.tradechainlab.services;

import com.tradechainlab.dto.WalletDto;
import com.tradechainlab.models.*;
import java.math.BigDecimal;
import java.util.List;

public interface WalletService {

    List<WalletDto> getUserWallets(Long userId);

    BigDecimal getTotalBalance(Long userId);

    Wallet createWalletForUser(User user, Currency currency);

    void deposit(Long userId, String currencyCode, BigDecimal amount, String description);

    BigDecimal getTotalBalanceInCurrency(Long userId, String targetCurrency);

    BigDecimal getTotalBalanceInUsd(Long userId);

    void reserveFunds(Long userId, String currencyCode, BigDecimal amount);

    void releaseReservedFunds(Long userId, Long walletId, BigDecimal amount);

    void performExchange(Long sellerId, String sellCurrencyCode, BigDecimal sellAmount,
                         Long buyerId, String buyCurrencyCode, BigDecimal buyAmount);

    Wallet getWalletOrThrow(Long userId, String currencyCode);

    void refundDealFunds(Deal deal, User refundTo);

    void completeDisputedDeal(Deal deal);
}