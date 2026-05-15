package com.tradechainlab.services.impl;

import com.tradechainlab.dto.WalletDto;
import com.tradechainlab.models.*;
import com.tradechainlab.models.enums.TransactionType;
import com.tradechainlab.repositories.*;
import com.tradechainlab.services.ExchangeRateService;
import com.tradechainlab.services.WalletService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class WalletServiceImpl implements WalletService {

    private static final Logger log = LoggerFactory.getLogger(WalletServiceImpl.class);

    private final WalletRepository walletRepository;
    private final UserRepository userRepository;
    private final CurrencyRepository currencyRepository;
    private final ExchangeRateService exchangeRateService;
    private final TransactionRepository transactionRepository;

    public WalletServiceImpl(WalletRepository walletRepository,
                             UserRepository userRepository,
                             CurrencyRepository currencyRepository,
                             ExchangeRateService exchangeRateService,
                             TransactionRepository transactionRepository) {
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
        this.currencyRepository = currencyRepository;
        this.exchangeRateService = exchangeRateService;
        this.transactionRepository = transactionRepository;
    }

    public List<WalletDto> getUserWallets(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return walletRepository.findByUser(user).stream()
                .map(WalletDto::new)
                .collect(Collectors.toList());
    }

    public BigDecimal getTotalBalance(Long userId) {
        return walletRepository.getTotalBalance(userId);
    }

    @Transactional
    public Wallet createWalletForUser(User user, Currency currency) {
        if (walletRepository.findByUserAndCurrency(user, currency).isPresent()) {
            return null;
        }

        Wallet wallet = Wallet.builder()
                .user(user)
                .currency(currency)
                .balance(BigDecimal.ZERO)
                .reservedBalance(BigDecimal.ZERO)
                .updatedAt(LocalDateTime.now())
                .build();

        return walletRepository.save(wallet);
    }

    @Transactional
    public void deposit(Long userId, String currencyCode, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Currency currency = currencyRepository.findByCode(currencyCode)
                .orElseThrow(() -> new RuntimeException("Currency not found: " + currencyCode));

        Wallet wallet = walletRepository.findByUserAndCurrency(user, currency)
                .orElseGet(() -> createWalletForUser(user, currency));

        BigDecimal oldBalance = wallet.getBalance();
        wallet.setBalance(oldBalance.add(amount));
        wallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.save(wallet);

        Transaction transaction = Transaction.builder()
                .user(user)
                .currency(currency)
                .amount(amount)
                .balanceBefore(oldBalance)
                .balanceAfter(wallet.getBalance())
                .type(TransactionType.DEPOSIT)
                .description(description)
                .createdAt(LocalDateTime.now())
                .build();
        transactionRepository.save(transaction);

        log.info("Deposited {} {} to user {}. Balance: {} -> {}",
                amount, currencyCode, user.getUsername(), oldBalance, wallet.getBalance());
    }

    public BigDecimal getTotalBalanceInCurrency(Long userId, String targetCurrency) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Wallet> wallets = walletRepository.findByUser(user);
        if (wallets.isEmpty()) {
            return BigDecimal.ZERO;
        }

        Set<String> currencyCodes = wallets.stream()
                .map(wallet -> wallet.getCurrency().getCode())
                .collect(Collectors.toSet());

        Map<String, BigDecimal> rates = exchangeRateService.getRatesForCurrencies(currencyCodes, targetCurrency);

        BigDecimal total = BigDecimal.ZERO;

        for (Wallet wallet : wallets) {
            String currencyCode = wallet.getCurrency().getCode();
            BigDecimal balance = wallet.getBalance();
            BigDecimal rate = rates.get(currencyCode);

            if (rate != null && rate.compareTo(BigDecimal.ZERO) > 0) {
                total = total.add(balance.multiply(rate));
            } else {
                log.warn("No rate for {}, skipping in total balance", currencyCode);
            }
        }

        return total;
    }

    public BigDecimal getTotalBalanceInUsd(Long userId) {
        return getTotalBalanceInCurrency(userId, "USD");
    }

    @Transactional
    public void reserveFunds(Long userId, String currencyCode, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Currency currency = currencyRepository.findByCode(currencyCode)
                .orElseThrow(() -> new RuntimeException("Currency not found: " + currencyCode));

        Wallet wallet = walletRepository.findByUserAndCurrencyWithLock(user, currency)
                .orElseThrow(() -> new RuntimeException("Wallet not found for currency: " + currencyCode));

        BigDecimal available = wallet.getBalance().subtract(wallet.getReservedBalance());

        if (available.compareTo(amount) < 0) {
            throw new IllegalStateException(
                    String.format("Insufficient funds. Available: %s %s, Required: %s %s",
                            available, currencyCode, amount, currencyCode));
        }

        wallet.setReservedBalance(wallet.getReservedBalance().add(amount));
        wallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.save(wallet);
    }

    @Transactional
    public void releaseReservedFunds(Long userId, Long walletId, BigDecimal amount) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (!wallet.getUser().getId().equals(userId)) {
            throw new SecurityException("Access denied");
        }

        if (wallet.getReservedBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Cannot release more than reserved");
        }

        wallet.setReservedBalance(wallet.getReservedBalance().subtract(amount));
        wallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.save(wallet);
    }

    @Transactional
    public void performExchange(
            Long sellerId, String sellCurrencyCode, BigDecimal sellAmount,
            Long buyerId, String buyCurrencyCode, BigDecimal buyAmount) {

        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("Seller not found"));
        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new RuntimeException("Buyer not found"));

        Currency sellCurrency = currencyRepository.findByCode(sellCurrencyCode)
                .orElseThrow(() -> new RuntimeException("Sell currency not found"));
        Currency receiveCurrency = currencyRepository.findByCode(buyCurrencyCode)
                .orElseThrow(() -> new RuntimeException("Buy currency not found"));

        Wallet sellerWallet = walletRepository.findByUserAndCurrencyWithLock(seller, sellCurrency)
                .orElseThrow(() -> new RuntimeException("Seller wallet not found"));

        if (sellerWallet.getReservedBalance().compareTo(sellAmount) < 0) {
            throw new IllegalStateException("Insufficient reserved balance");
        }

        BigDecimal sellerBalanceBefore = sellerWallet.getBalance();
        sellerWallet.setBalance(sellerWallet.getBalance().subtract(sellAmount));
        sellerWallet.setReservedBalance(sellerWallet.getReservedBalance().subtract(sellAmount));
        sellerWallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.save(sellerWallet);

        Transaction sellTx = Transaction.builder()
                .user(seller)
                .currency(sellCurrency)
                .amount(sellAmount.negate())
                .balanceBefore(sellerBalanceBefore)
                .balanceAfter(sellerWallet.getBalance())
                .type(TransactionType.TRADE_SELL)
                .description("Trade sell to " + buyer.getUsername())
                .createdAt(LocalDateTime.now())
                .build();
        transactionRepository.save(sellTx);

        Wallet sellerReceiveWallet = walletRepository.findByUserAndCurrencyWithLock(seller, receiveCurrency)
                .orElseGet(() -> createWalletForUser(seller, receiveCurrency));

        BigDecimal sellerReceiveBefore = sellerReceiveWallet.getBalance();
        sellerReceiveWallet.setBalance(sellerReceiveWallet.getBalance().add(buyAmount));
        sellerReceiveWallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.save(sellerReceiveWallet);

        Transaction buyTx = Transaction.builder()
                .user(seller)
                .currency(receiveCurrency)
                .amount(buyAmount)
                .balanceBefore(sellerReceiveBefore)
                .balanceAfter(sellerReceiveWallet.getBalance())
                .type(TransactionType.TRADE_BUY)
                .description("Trade receive from " + buyer.getUsername())
                .createdAt(LocalDateTime.now())
                .build();
        transactionRepository.save(buyTx);

        Wallet buyerWallet = walletRepository.findByUserAndCurrencyWithLock(buyer, receiveCurrency)
                .orElseThrow(() -> new RuntimeException("Buyer wallet not found"));

        if (buyerWallet.getReservedBalance().compareTo(buyAmount) < 0) {
            throw new IllegalStateException("Insufficient reserved balance for buyer");
        }

        BigDecimal buyerBalanceBefore = buyerWallet.getBalance();
        buyerWallet.setBalance(buyerWallet.getBalance().subtract(buyAmount));
        buyerWallet.setReservedBalance(buyerWallet.getReservedBalance().subtract(buyAmount));
        buyerWallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.save(buyerWallet);

        Transaction buyerSellTx = Transaction.builder()
                .user(buyer)
                .currency(receiveCurrency)
                .amount(buyAmount.negate())
                .balanceBefore(buyerBalanceBefore)
                .balanceAfter(buyerWallet.getBalance())
                .type(TransactionType.TRADE_BUY)
                .description("Trade buy from " + seller.getUsername())
                .createdAt(LocalDateTime.now())
                .build();
        transactionRepository.save(buyerSellTx);

        Wallet buyerReceiveWallet = walletRepository.findByUserAndCurrencyWithLock(buyer, sellCurrency)
                .orElseGet(() -> createWalletForUser(buyer, sellCurrency));

        BigDecimal buyerReceiveBefore = buyerReceiveWallet.getBalance();
        buyerReceiveWallet.setBalance(buyerReceiveWallet.getBalance().add(sellAmount));
        buyerReceiveWallet.setUpdatedAt(LocalDateTime.now());
        walletRepository.save(buyerReceiveWallet);

        Transaction buyerReceiveTx = Transaction.builder()
                .user(buyer)
                .currency(sellCurrency)
                .amount(sellAmount)
                .balanceBefore(buyerReceiveBefore)
                .balanceAfter(buyerReceiveWallet.getBalance())
                .type(TransactionType.TRADE_SELL)
                .description("Trade receive from " + seller.getUsername())
                .createdAt(LocalDateTime.now())
                .build();
        transactionRepository.save(buyerReceiveTx);

        log.info("Exchange completed: {} {} (seller={}) <-> {} {} (buyer={})",
                sellAmount, sellCurrencyCode, seller.getUsername(), buyAmount, buyCurrencyCode, buyer.getUsername());
    }

    @Transactional(readOnly = true)
    public Wallet getWalletOrThrow(Long userId, String currencyCode) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Currency currency = currencyRepository.findByCode(currencyCode)
                .orElseThrow(() -> new RuntimeException("Currency not found"));
        return walletRepository.findByUserAndCurrency(user, currency)
                .orElseThrow(() -> new RuntimeException("Wallet not found for " + currencyCode));
    }

    @Transactional
    public void refundDealFunds(Deal deal, User refundTo) {
        Wallet sellerWallet = walletRepository.findByUserAndCurrencyWithLock(
                        deal.getSeller(), deal.getSellCurrency())
                .orElseThrow(() -> new RuntimeException("Seller wallet not found"));

        if (sellerWallet.getReservedBalance().compareTo(deal.getSellAmount()) >= 0) {
            sellerWallet.setReservedBalance(sellerWallet.getReservedBalance().subtract(deal.getSellAmount()));
            sellerWallet.setUpdatedAt(LocalDateTime.now());
            walletRepository.save(sellerWallet);
        }

        Wallet buyerWallet = walletRepository.findByUserAndCurrencyWithLock(
                        deal.getBuyer(), deal.getBuyCurrency())
                .orElseThrow(() -> new RuntimeException("Buyer wallet not found"));

        if (buyerWallet.getReservedBalance().compareTo(deal.getBuyAmount()) >= 0) {
            buyerWallet.setReservedBalance(buyerWallet.getReservedBalance().subtract(deal.getBuyAmount()));
            buyerWallet.setUpdatedAt(LocalDateTime.now());
            walletRepository.save(buyerWallet);
        }

        log.info("Refunded deal #{} funds: seller={}, buyer={}",
                deal.getId(), deal.getSeller().getUsername(), deal.getBuyer().getUsername());
    }

    @Transactional
    public void completeDisputedDeal(Deal deal) {
        performExchange(
                deal.getSeller().getId(),
                deal.getSellCurrency().getCode(),
                deal.getSellAmount(),
                deal.getBuyer().getId(),
                deal.getBuyCurrency().getCode(),
                deal.getBuyAmount()
        );
    }
}