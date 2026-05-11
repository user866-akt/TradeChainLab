package com.tradechainlab.services;

import com.tradechainlab.models.Currency;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface ExchangeRateService {

    BigDecimal getRate(String fromCurrency, String toCurrency);

    Map<String, BigDecimal> getRatesForCurrencies(Set<String> currencyCodes, String targetCurrency);

    List<Currency> getAvailableFiatCurrencies();
}