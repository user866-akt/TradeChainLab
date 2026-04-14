package com.tradechainlab.dto;

import com.tradechainlab.models.Wallet;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WalletDto {
    private Long id;
    private String currencyCode;
    private String currencyName;
    private String currencyType;
    private String iconUrl;
    private BigDecimal balance;
    private BigDecimal reservedBalance;
    private BigDecimal availableBalance;

    public WalletDto(Wallet wallet) {
        this.id = wallet.getId();
        this.currencyCode = wallet.getCurrency().getCode();
        this.currencyName = wallet.getCurrency().getName();
        this.currencyType = wallet.getCurrency().getType().name();
        this.iconUrl = wallet.getCurrency().getIconUrl();
        this.balance = wallet.getBalance();
        this.reservedBalance = wallet.getReservedBalance();
        this.availableBalance = balance.subtract(reservedBalance);
    }
}