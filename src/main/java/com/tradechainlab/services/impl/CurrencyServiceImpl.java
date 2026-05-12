package com.tradechainlab.services.impl;

import com.tradechainlab.models.Currency;
import com.tradechainlab.models.enums.CurrencyType;
import com.tradechainlab.repositories.CurrencyRepository;
import com.tradechainlab.services.CurrencyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class CurrencyServiceImpl implements CurrencyService {

    private final CurrencyRepository currencyRepository;

    public CurrencyServiceImpl(CurrencyRepository currencyRepository) {
        this.currencyRepository = currencyRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Currency> findAll() {
        return currencyRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Currency> findById(Long id) {
        return currencyRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Currency> findByCode(String code) {
        return currencyRepository.findByCode(code);
    }

    @Override
    @Transactional
    public Currency create(String code, String name, String type, String iconUrl, BigDecimal minAmount) {
        if (currencyRepository.findByCode(code).isPresent()) {
            throw new IllegalArgumentException("Currency with code '" + code + "' already exists");
        }

        Currency currency = new Currency();
        currency.setCode(code.toUpperCase());
        currency.setName(name);
        currency.setType(CurrencyType.valueOf(type.toUpperCase()));
        currency.setIconUrl(iconUrl);
        currency.setMinAmount(minAmount != null ? minAmount : new BigDecimal("0.000001"));

        return currencyRepository.save(currency);
    }

    @Override
    @Transactional
    public Optional<Currency> update(Long id, String code, String name, String type, String iconUrl, BigDecimal minAmount) {
        return currencyRepository.findById(id).map(currency -> {
            if (code != null && !code.isBlank()) {
                currency.setCode(code.toUpperCase());
            }
            if (name != null && !name.isBlank()) {
                currency.setName(name);
            }
            if (type != null && !type.isBlank()) {
                currency.setType(CurrencyType.valueOf(type.toUpperCase()));
            }
            if (iconUrl != null && !iconUrl.isBlank()) {
                currency.setIconUrl(iconUrl);
            }
            if (minAmount != null) {
                currency.setMinAmount(minAmount);
            }
            return currencyRepository.save(currency);
        });
    }

    @Override
    @Transactional
    public boolean delete(Long id) {
        if (!currencyRepository.existsById(id)) {
            return false;
        }
        currencyRepository.deleteById(id);
        return true;
    }
}