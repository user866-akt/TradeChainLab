package com.tradechainlab.services;

import com.tradechainlab.models.Currency;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface CurrencyService {

    List<Currency> findAll();

    Optional<Currency> findById(Long id);

    Optional<Currency> findByCode(String code);

    Currency create(String code, String name, String type, String iconUrl, BigDecimal minAmount);

    Optional<Currency> update(Long id, String code, String name, String type, String iconUrl, BigDecimal minAmount);

    boolean delete(Long id);
}