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
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class ExchangeRateServiceImpl implements ExchangeRateService {

    private static final Logger log = LoggerFactory.getLogger(ExchangeRateServiceImpl.class);

    private final OkHttpClient httpClient = new OkHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final CurrencyRepository currencyRepository;
    private final RedisTemplate<String, String> redisTemplate;

    private static final String COINGECKO_API_URL = "https://api.coingecko.com/api/v3/simple/price";
    private static final String COINGECKO_COINS_LIST_URL = "https://api.coingecko.com/api/v3/coins/list";
    private static final String EXCHANGE_RATE_API_URL = "https://api.exchangerate-api.com/v4/latest/USD";

    private static final String REDIS_CRYPTO_PREFIX = "rate:crypto:";
    private static final String REDIS_FIAT_PREFIX = "rate:fiat:";
    private static final String REDIS_FIAT_TS = "rate:fiat:ts";

    private final Map<String, String> coinIdMapping = new ConcurrentHashMap<>();

    private static final long FIAT_TTL_HOURS = 2;
    private static final long CRYPTO_TTL_SECONDS = 60;

    public ExchangeRateServiceImpl(CurrencyRepository currencyRepository,
                                   RedisTemplate<String, String> redisTemplate) {
        this.currencyRepository = currencyRepository;
        this.redisTemplate = redisTemplate;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void init() {
        loadCoinGeckoIds();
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

        BigDecimal fromToUsd = getRateToUsd(fromCurr);
        BigDecimal toToUsd = getRateToUsd(toCurr);

        if (fromToUsd == null || toToUsd == null || fromToUsd.compareTo(BigDecimal.ZERO) <= 0 || toToUsd.compareTo(BigDecimal.ZERO) <= 0) {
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
            return getFiatRate(code);
        }
        return getCryptoRate(currency);
    }

    private BigDecimal getFiatRate(String code) {
        String tsStr = redisTemplate.opsForValue().get(REDIS_FIAT_TS);
        if (tsStr == null || System.currentTimeMillis() - Long.parseLong(tsStr) > TimeUnit.HOURS.toMillis(FIAT_TTL_HOURS)) {
            loadFiatRates();
        }

        String val = redisTemplate.opsForValue().get(REDIS_FIAT_PREFIX + code);
        if (val == null) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.ONE.divide(new BigDecimal(val), 8, RoundingMode.HALF_UP);
    }

    private BigDecimal getCryptoRate(Currency currency) {
        String coinId = findCoinGeckoId(currency);
        if (coinId == null) {
            return BigDecimal.ZERO;
        }

        String key = REDIS_CRYPTO_PREFIX + coinId;
        String cached = redisTemplate.opsForValue().get(key);
        if (cached != null) {
            return new BigDecimal(cached);
        }

        BigDecimal rate = fetchCryptoRate(coinId);
        if (rate != null && rate.compareTo(BigDecimal.ZERO) > 0) {
            redisTemplate.opsForValue().set(key, rate.toPlainString(), CRYPTO_TTL_SECONDS, TimeUnit.SECONDS);
        }
        return rate != null ? rate : BigDecimal.ZERO;
    }

    private BigDecimal fetchCryptoRate(String coinId) {
        HttpUrl url = HttpUrl.parse(COINGECKO_API_URL).newBuilder()
                .addQueryParameter("ids", coinId)
                .addQueryParameter("vs_currencies", "usd")
                .build();

        try (Response response = httpClient.newCall(new Request.Builder().url(url).header("Accept", "application/json").build()).execute()) {
            if (!response.isSuccessful() || response.body() == null) return null;
            JsonNode node = objectMapper.readTree(response.body().string()).get(coinId);
            if (node != null && node.has("usd")) {
                return node.get("usd").decimalValue();
            }
        } catch (IOException e) {
            log.error("CoinGecko error for {}: {}", coinId, e.getMessage());
        }
        return null;
    }

    private void loadFiatRates() {
        try (Response response = httpClient.newCall(new Request.Builder().url(EXCHANGE_RATE_API_URL).header("Accept", "application/json").build()).execute()) {
            if (!response.isSuccessful() || response.body() == null) return;
            JsonNode rates = objectMapper.readTree(response.body().string()).get("rates");
            if (rates != null) {
                rates.fields().forEachRemaining(e -> {
                    redisTemplate.opsForValue().set(REDIS_FIAT_PREFIX + e.getKey(), e.getValue().decimalValue().toPlainString(), FIAT_TTL_HOURS, TimeUnit.HOURS);
                });
                redisTemplate.opsForValue().set(REDIS_FIAT_TS, String.valueOf(System.currentTimeMillis()), FIAT_TTL_HOURS, TimeUnit.HOURS);
                log.info("Loaded {} fiat rates into Redis", rates.size());
            }
        } catch (IOException e) {
            log.error("Fiat rates error: {}", e.getMessage());
        }
    }

    private void loadCoinGeckoIds() {
        Map<String, Currency> dbCurrencies = currencyRepository.findAll().stream()
                .collect(Collectors.toMap(c -> c.getCode().toUpperCase(), c -> c));

        try (Response response = httpClient.newCall(new Request.Builder().url(COINGECKO_COINS_LIST_URL).header("Accept", "application/json").build()).execute()) {
            if (!response.isSuccessful() || response.body() == null) return;
            JsonNode arr = objectMapper.readTree(response.body().string());
            Map<String, List<CoinInfo>> map = new HashMap<>();
            if (arr.isArray()) {
                arr.forEach(n -> map.computeIfAbsent(n.get("symbol").asText().toUpperCase(), k -> new ArrayList<>()).add(new CoinInfo(n.get("id").asText(), n.get("name").asText())));
                map.forEach((sym, coins) -> {
                    Currency db = dbCurrencies.get(sym);
                    String target = db != null ? db.getName() : sym;
                    coins.stream().filter(c -> c.name.equalsIgnoreCase(target)).findFirst().ifPresentOrElse(c -> coinIdMapping.put(sym, c.id), () -> coinIdMapping.put(sym, coins.get(0).id));
                });
            }
        } catch (IOException e) {
            log.error("CoinGecko list error: {}", e.getMessage());
        }
    }

    @Override
    public Map<String, BigDecimal> getRatesForCurrencies(Set<String> currencyCodes, String targetCurrency) {
        if (currencyCodes == null || currencyCodes.isEmpty()) return new HashMap<>();

        Map<String, BigDecimal> toUsd = new HashMap<>();
        for (String code : currencyCodes) {
            if ("USD".equalsIgnoreCase(code)) { toUsd.put(code.toUpperCase(), BigDecimal.ONE); continue; }
            Currency c = currencyRepository.findByCode(code.toUpperCase()).orElse(null);
            toUsd.put(code.toUpperCase(), c != null ? getRateToUsd(c) : BigDecimal.ZERO);
        }

        BigDecimal target = "USD".equalsIgnoreCase(targetCurrency) ? BigDecimal.ONE : getRateToUsd(currencyRepository.findByCode(targetCurrency.toUpperCase()).orElseThrow());
        Map<String, BigDecimal> result = new HashMap<>();
        toUsd.forEach((code, rate) -> result.put(code, rate.compareTo(BigDecimal.ZERO) > 0 ? rate.divide(target, 8, RoundingMode.HALF_UP) : BigDecimal.ZERO));
        result.put(targetCurrency.toUpperCase(), BigDecimal.ONE);
        return result;
    }

    private String findCoinGeckoId(Currency c) {
        if (c.isFiat()) return null;
        String id = coinIdMapping.get(c.getCode().toUpperCase());
        if (id != null && !id.toLowerCase().contains(c.getName().toLowerCase().replace(" ", "-"))) {
            return coinIdMapping.values().stream().filter(v -> v.toLowerCase().contains(c.getName().toLowerCase().replace(" ", "-"))).findFirst().orElse(id);
        }
        return id;
    }

    @Override
    public List<Currency> getAvailableFiatCurrencies() {
        return currencyRepository.findAll().stream().filter(Currency::isFiat).collect(Collectors.toList());
    }

    private record CoinInfo(String id, String name) {}
}