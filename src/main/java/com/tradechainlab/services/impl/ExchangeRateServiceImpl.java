package com.tradechainlab.services.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tradechainlab.models.Currency;
import com.tradechainlab.repositories.CurrencyRepository;
import com.tradechainlab.services.ExchangeRateService;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class ExchangeRateServiceImpl implements ExchangeRateService {

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final CurrencyRepository currencyRepository;

    private static final String COINGECKO_API_URL = "https://api.coingecko.com/api/v3/simple/price";
    private static final String COINGECKO_COINS_LIST_URL = "https://api.coingecko.com/api/v3/coins/list";
    private static final String EXCHANGE_RATE_API_URL = "https://api.exchangerate-api.com/v4/latest/USD";

    private final Map<String, String> coinIdMapping = new ConcurrentHashMap<>();
    private Map<String, BigDecimal> fiatRatesToUsd = new ConcurrentHashMap<>();
    private long fiatRatesTimestamp = 0;
    private static final long FIAT_RATES_TTL = 3600000;

    public ExchangeRateServiceImpl(CurrencyRepository currencyRepository) {
        this.httpClient = new OkHttpClient();
        this.objectMapper = new ObjectMapper();
        this.currencyRepository = currencyRepository;
    }

    @PostConstruct
    public void init() {
        loadCoinGeckoIds();
        loadFiatRates();
    }

    private void loadCoinGeckoIds() {
        try {
            Request request = new Request.Builder()
                    .url(COINGECKO_COINS_LIST_URL)
                    .header("Accept", "application/json")
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    return;
                }

                String body = response.body().string();
                JsonNode coinsArray = objectMapper.readTree(body);
                Map<String, List<CoinInfo>> symbolMap = new HashMap<>();

                if (coinsArray.isArray()) {
                    for (JsonNode coinNode : coinsArray) {
                        String id = coinNode.get("id").asText();
                        String symbol = coinNode.get("symbol").asText().toUpperCase();
                        String name = coinNode.get("name").asText();
                        symbolMap.computeIfAbsent(symbol, k -> new ArrayList<>())
                                .add(new CoinInfo(id, name));
                    }

                    for (Map.Entry<String, List<CoinInfo>> entry : symbolMap.entrySet()) {
                        String symbol = entry.getKey();
                        List<CoinInfo> coins = entry.getValue();
                        String expectedName = getExpectedNameForSymbol(symbol);

                        for (CoinInfo coin : coins) {
                            if (coin.name.equalsIgnoreCase(expectedName)) {
                                coinIdMapping.put(symbol, coin.id);
                                break;
                            }
                        }

                        if (!coinIdMapping.containsKey(symbol) && !coins.isEmpty()) {
                            coinIdMapping.put(symbol, coins.get(0).id);
                        }
                    }
                }
            }
        } catch (Exception e) {
        }
    }

    private void loadFiatRates() {
        try {
            Request request = new Request.Builder()
                    .url(EXCHANGE_RATE_API_URL)
                    .header("Accept", "application/json")
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    return;
                }

                String body = response.body().string();
                JsonNode root = objectMapper.readTree(body);
                JsonNode rates = root.get("rates");

                if (rates != null) {
                    rates.fields().forEachRemaining(entry -> {
                        fiatRatesToUsd.put(entry.getKey(), entry.getValue().decimalValue());
                    });
                    fiatRatesTimestamp = System.currentTimeMillis();
                }
            }
        } catch (Exception e) {
        }
    }

    private String getExpectedNameForSymbol(String symbol) {
        return switch (symbol) {
            case "BTC" -> "Bitcoin";
            case "ETH" -> "Ethereum";
            case "USDT" -> "Tether";
            case "USDC" -> "USDC";
            case "BNB" -> "BNB";
            case "XRP" -> "XRP";
            case "ADA" -> "Cardano";
            case "SOL" -> "Solana";
            case "DOGE" -> "Dogecoin";
            case "DOT" -> "Polkadot";
            default -> symbol;
        };
    }

    private static class CoinInfo {
        String id;
        String name;
        CoinInfo(String id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    public BigDecimal getRate(String fromCurrency, String toCurrency) {
        if (fromCurrency.equalsIgnoreCase(toCurrency)) {
            return BigDecimal.ONE;
        }

        Currency fromCurr = currencyRepository.findByCode(fromCurrency.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Currency not found: " + fromCurrency));
        Currency toCurr = currencyRepository.findByCode(toCurrency.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Currency not found: " + toCurrency));

        BigDecimal fromToUsd = getRateToUsd(fromCurr);
        BigDecimal toToUsd = getRateToUsd(toCurr);

        if (fromToUsd != null && toToUsd != null &&
                fromToUsd.compareTo(BigDecimal.ZERO) > 0 &&
                toToUsd.compareTo(BigDecimal.ZERO) > 0) {
            return fromToUsd.divide(toToUsd, 8, RoundingMode.HALF_UP);
        }

        return BigDecimal.ZERO;
    }

    private BigDecimal getRateToUsd(Currency currency) {
        String code = currency.getCode();

        if ("USD".equalsIgnoreCase(code)) {
            return BigDecimal.ONE;
        }

        if (currency.isFiat()) {
            BigDecimal usdToFiat = fiatRatesToUsd.get(code);
            if (usdToFiat != null && usdToFiat.compareTo(BigDecimal.ZERO) > 0) {
                return BigDecimal.ONE.divide(usdToFiat, 8, RoundingMode.HALF_UP);
            }
            return BigDecimal.ZERO;
        }

        return getCryptoToUsdRate(currency);
    }

    private BigDecimal getCryptoToUsdRate(Currency currency) {
        String coinId = findCoinGeckoId(currency);

        if (coinId == null) {
            return BigDecimal.ZERO;
        }

        HttpUrl url = HttpUrl.parse(COINGECKO_API_URL).newBuilder()
                .addQueryParameter("ids", coinId)
                .addQueryParameter("vs_currencies", "usd")
                .build();

        Request request = new Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                return BigDecimal.ZERO;
            }

            String body = response.body().string();
            JsonNode root = objectMapper.readTree(body);
            JsonNode coinNode = root.get(coinId);

            if (coinNode != null) {
                JsonNode usdNode = coinNode.get("usd");
                if (usdNode != null && usdNode.isNumber()) {
                    return usdNode.decimalValue();
                }
            }
        } catch (IOException e) {
        }

        return BigDecimal.ZERO;
    }

    public Map<String, BigDecimal> getRatesForCurrencies(Set<String> currencyCodes, String targetCurrency) {
        if (currencyCodes == null || currencyCodes.isEmpty()) {
            return new HashMap<>();
        }

        if (System.currentTimeMillis() - fiatRatesTimestamp > FIAT_RATES_TTL) {
            loadFiatRates();
        }

        Map<String, BigDecimal> result = new HashMap<>();
        Map<String, BigDecimal> ratesToUsd = new HashMap<>();

        for (String code : currencyCodes) {
            String upperCode = code.toUpperCase();

            if ("USD".equalsIgnoreCase(code)) {
                ratesToUsd.put(upperCode, BigDecimal.ONE);
                continue;
            }

            Currency currency = currencyRepository.findByCode(upperCode).orElse(null);
            if (currency == null) {
                ratesToUsd.put(upperCode, BigDecimal.ZERO);
                continue;
            }

            BigDecimal rate = getRateToUsd(currency);
            ratesToUsd.put(upperCode, rate != null ? rate : BigDecimal.ZERO);
        }

        BigDecimal targetToUsd = BigDecimal.ONE;
        if (!"USD".equalsIgnoreCase(targetCurrency)) {
            Currency targetCurr = currencyRepository.findByCode(targetCurrency.toUpperCase()).orElse(null);
            if (targetCurr != null) {
                targetToUsd = getRateToUsd(targetCurr);
            }
        }

        if (targetToUsd != null && targetToUsd.compareTo(BigDecimal.ZERO) > 0) {
            for (Map.Entry<String, BigDecimal> entry : ratesToUsd.entrySet()) {
                String code = entry.getKey();
                BigDecimal rateToUsd = entry.getValue();

                if (rateToUsd.compareTo(BigDecimal.ZERO) > 0) {
                    result.put(code, rateToUsd.divide(targetToUsd, 8, RoundingMode.HALF_UP));
                } else {
                    result.put(code, BigDecimal.ZERO);
                }
            }
        }

        result.put(targetCurrency.toUpperCase(), BigDecimal.ONE);
        return result;
    }

    private String findCoinGeckoId(Currency currency) {
        if (currency.isFiat()) {
            return null;
        }

        String code = currency.getCode().toUpperCase();
        String name = currency.getName();
        String id = coinIdMapping.get(code);

        if (id != null && !matchesName(id, name)) {
            for (Map.Entry<String, String> entry : coinIdMapping.entrySet()) {
                if (entry.getKey().equals(code) && matchesName(entry.getValue(), name)) {
                    return entry.getValue();
                }
            }
        }

        return id;
    }

    private boolean matchesName(String coinId, String expectedName) {
        return coinId.toLowerCase().contains(expectedName.toLowerCase().replace(" ", "-")) ||
                expectedName.toLowerCase().contains(coinId.toLowerCase());
    }

    public List<Currency> getAvailableFiatCurrencies() {
        return currencyRepository.findAll().stream()
                .filter(Currency::isFiat)
                .collect(Collectors.toList());
    }
}