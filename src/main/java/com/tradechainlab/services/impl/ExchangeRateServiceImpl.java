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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger log = LoggerFactory.getLogger(ExchangeRateServiceImpl.class);

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final CurrencyRepository currencyRepository;

    private static final String COINGECKO_API_URL       = "https://api.coingecko.com/api/v3/simple/price";
    private static final String COINGECKO_COINS_LIST_URL = "https://api.coingecko.com/api/v3/coins/list";
    private static final String EXCHANGE_RATE_API_URL   = "https://api.exchangerate-api.com/v4/latest/USD";

    private final Map<String, String>     coinIdMapping      = new ConcurrentHashMap<>();
    private       Map<String, BigDecimal> fiatRatesToUsd     = new ConcurrentHashMap<>();
    private       long                    fiatRatesTimestamp = 0;

    private final Map<String, BigDecimal> cryptoRatesCache     = new ConcurrentHashMap<>();
    private final Map<String, Long>       cryptoRatesTimestamp = new ConcurrentHashMap<>();

    private static final long FIAT_RATES_TTL   = 3_600_000L;
    private static final long CRYPTO_RATES_TTL =    60_000L;

    public ExchangeRateServiceImpl(CurrencyRepository currencyRepository) {
        this.httpClient   = new OkHttpClient();
        this.objectMapper = new ObjectMapper();
        this.currencyRepository = currencyRepository;
    }

    @PostConstruct
    public void init() {
        loadCoinGeckoIds();
        loadFiatRates();
    }

    @Override
    public BigDecimal getRate(String fromCurrency, String toCurrency) {
        if (fromCurrency.equalsIgnoreCase(toCurrency)) {
            return BigDecimal.ONE;
        }

        Currency fromCurr = currencyRepository.findByCode(fromCurrency.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Currency not found: " + fromCurrency));
        Currency toCurr = currencyRepository.findByCode(toCurrency.toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Currency not found: " + toCurrency));

        if (System.currentTimeMillis() - fiatRatesTimestamp > FIAT_RATES_TTL) {
            loadFiatRates();
        }

        BigDecimal fromToUsd = getRateToUsd(fromCurr);
        BigDecimal toToUsd   = getRateToUsd(toCurr);

        if (fromToUsd == null || toToUsd == null) {
            log.warn("getRate({}, {}): one of the rates is null — from={}, to={}", fromCurrency, toCurrency, fromToUsd, toToUsd);
            return BigDecimal.ZERO;
        }

        if (fromToUsd.compareTo(BigDecimal.ZERO) <= 0 || toToUsd.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("getRate({}, {}): zero rate — fromUSD={}, toUSD={}", fromCurrency, toCurrency, fromToUsd, toToUsd);
            return BigDecimal.ZERO;
        }

        return fromToUsd.divide(toToUsd, 8, RoundingMode.HALF_UP);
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
            log.warn("No fiat rate for {}", code);
            return BigDecimal.ZERO;
        }

        return getCryptoToUsdRate(currency);
    }

    private BigDecimal getCryptoToUsdRate(Currency currency) {
        String coinId = findCoinGeckoId(currency);

        if (coinId == null) {
            log.warn("No CoinGecko ID for currency={}", currency.getCode());
            return BigDecimal.ZERO;
        }

        Long lastFetch = cryptoRatesTimestamp.get(coinId);
        if (lastFetch != null && System.currentTimeMillis() - lastFetch < CRYPTO_RATES_TTL) {
            BigDecimal cached = cryptoRatesCache.get(coinId);
            if (cached != null) {
                log.debug("Cache hit for coinId={}: {}", coinId, cached);
                return cached;
            }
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
                log.warn("CoinGecko API error for coinId={}: HTTP {}", coinId, response.code());
                return staleCacheOrZero(coinId);
            }

            String body = response.body().string();
            JsonNode root = objectMapper.readTree(body);
            JsonNode coinNode = root.get(coinId);

            if (coinNode == null) {
                log.warn("CoinGecko: no data for coinId={}", coinId);
                return staleCacheOrZero(coinId);
            }

            JsonNode usdNode = coinNode.get("usd");
            if (usdNode == null || !usdNode.isNumber()) {
                log.warn("CoinGecko: no USD price for coinId={}", coinId);
                return staleCacheOrZero(coinId);
            }

            BigDecimal rate = usdNode.decimalValue();
            cryptoRatesCache.put(coinId, rate);
            cryptoRatesTimestamp.put(coinId, System.currentTimeMillis());
            log.debug("Fetched fresh rate for coinId={}: {} USD", coinId, rate);
            return rate;

        } catch (IOException e) {
            log.error("Network error fetching rate for coinId={}: {}", coinId, e.getMessage());
            return staleCacheOrZero(coinId);
        }
    }

    private BigDecimal staleCacheOrZero(String coinId) {
        BigDecimal stale = cryptoRatesCache.get(coinId);
        if (stale != null) {
            log.warn("Returning stale cache for coinId={}: {}", coinId, stale);
            return stale;
        }
        return BigDecimal.ZERO;
    }

    private void loadFiatRates() {
        try {
            Request request = new Request.Builder()
                    .url(EXCHANGE_RATE_API_URL)
                    .header("Accept", "application/json")
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    log.warn("Fiat rates API error: HTTP {}", response.code());
                    return;
                }

                String body = response.body().string();
                JsonNode root = objectMapper.readTree(body);
                JsonNode rates = root.get("rates");

                if (rates != null) {
                    Map<String, BigDecimal> newRates = new ConcurrentHashMap<>();
                    rates.fields().forEachRemaining(entry ->
                            newRates.put(entry.getKey(), entry.getValue().decimalValue()));
                    fiatRatesToUsd = newRates;
                    fiatRatesTimestamp = System.currentTimeMillis();
                    log.info("Loaded {} fiat rates", newRates.size());
                } else {
                    log.warn("Fiat rates API: no 'rates' field in response");
                }
            }
        } catch (Exception e) {
            log.error("Failed to load fiat rates: {}", e.getMessage());
        }
    }

    private void loadCoinGeckoIds() {
        try {
            Request request = new Request.Builder()
                    .url(COINGECKO_COINS_LIST_URL)
                    .header("Accept", "application/json")
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    log.warn("CoinGecko coins list API error: HTTP {}", response.code());
                    return;
                }

                String body = response.body().string();
                JsonNode coinsArray = objectMapper.readTree(body);
                Map<String, List<CoinInfo>> symbolMap = new HashMap<>();

                if (coinsArray.isArray()) {
                    for (JsonNode coinNode : coinsArray) {
                        String id     = coinNode.get("id").asText();
                        String symbol = coinNode.get("symbol").asText().toUpperCase();
                        String name   = coinNode.get("name").asText();
                        symbolMap.computeIfAbsent(symbol, k -> new ArrayList<>())
                                .add(new CoinInfo(id, name));
                    }

                    for (Map.Entry<String, List<CoinInfo>> entry : symbolMap.entrySet()) {
                        String symbol = entry.getKey();
                        List<CoinInfo> coins = entry.getValue();
                        String expectedName = getExpectedNameForSymbol(symbol);

                        boolean found = false;
                        for (CoinInfo coin : coins) {
                            if (coin.name.equalsIgnoreCase(expectedName)) {
                                coinIdMapping.put(symbol, coin.id);
                                found = true;
                                break;
                            }
                        }

                        if (!found && !coins.isEmpty()) {
                            coinIdMapping.put(symbol, coins.get(0).id);
                        }
                    }

                    log.info("Loaded {} coin ID mappings from CoinGecko", coinIdMapping.size());
                }
            }
        } catch (Exception e) {
            log.error("Failed to load CoinGecko coin list: {}", e.getMessage());
        }
    }

    @Override
    public Map<String, BigDecimal> getRatesForCurrencies(Set<String> currencyCodes, String targetCurrency) {
        if (currencyCodes == null || currencyCodes.isEmpty()) {
            return new HashMap<>();
        }

        if (System.currentTimeMillis() - fiatRatesTimestamp > FIAT_RATES_TTL) {
            loadFiatRates();
        }

        Map<String, BigDecimal> ratesToUsd = new HashMap<>();

        for (String code : currencyCodes) {
            String upperCode = code.toUpperCase();

            if ("USD".equalsIgnoreCase(code)) {
                ratesToUsd.put(upperCode, BigDecimal.ONE);
                continue;
            }

            Currency currency = currencyRepository.findByCode(upperCode).orElse(null);
            if (currency == null) {
                log.warn("getRatesForCurrencies: currency not found: {}", upperCode);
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
                BigDecimal t = getRateToUsd(targetCurr);
                if (t != null && t.compareTo(BigDecimal.ZERO) > 0) {
                    targetToUsd = t;
                } else {
                    log.warn("getRatesForCurrencies: cannot resolve targetCurrency={}", targetCurrency);
                }
            }
        }

        Map<String, BigDecimal> result = new HashMap<>();
        for (Map.Entry<String, BigDecimal> entry : ratesToUsd.entrySet()) {
            String code      = entry.getKey();
            BigDecimal rateToUsd = entry.getValue();
            if (rateToUsd.compareTo(BigDecimal.ZERO) > 0) {
                result.put(code, rateToUsd.divide(targetToUsd, 8, RoundingMode.HALF_UP));
            } else {
                result.put(code, BigDecimal.ZERO);
            }
        }

        result.put(targetCurrency.toUpperCase(), BigDecimal.ONE);
        return result;
    }

    private String findCoinGeckoId(Currency currency) {
        if (currency.isFiat()) return null;

        String code = currency.getCode().toUpperCase();
        String name = currency.getName();
        String id   = coinIdMapping.get(code);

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

    private String getExpectedNameForSymbol(String symbol) {
        return switch (symbol) {
            case "BTC"  -> "Bitcoin";
            case "ETH"  -> "Ethereum";
            case "USDT" -> "Tether";
            case "USDC" -> "USDC";
            case "BNB"  -> "BNB";
            case "XRP"  -> "XRP";
            case "ADA"  -> "Cardano";
            case "SOL"  -> "Solana";
            case "DOGE" -> "Dogecoin";
            case "DOT"  -> "Polkadot";
            default     -> symbol;
        };
    }

    @Override
    public List<Currency> getAvailableFiatCurrencies() {
        return currencyRepository.findAll().stream()
                .filter(Currency::isFiat)
                .collect(Collectors.toList());
    }

    private static class CoinInfo {
        final String id;
        final String name;
        CoinInfo(String id, String name) {
            this.id   = id;
            this.name = name;
        }
    }
}