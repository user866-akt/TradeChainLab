package com.tradechainlab.controllers;

import com.tradechainlab.api.generated.api.CurrencyApi;
import com.tradechainlab.api.generated.dto.CreateCurrencyRequest;
import com.tradechainlab.api.generated.dto.Currency;
import com.tradechainlab.api.generated.dto.UpdateCurrencyRequest;
import com.tradechainlab.services.CurrencyService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CurrencyRestController implements CurrencyApi {

    private final CurrencyService currencyService;

    public CurrencyRestController(CurrencyService currencyService) {
        this.currencyService = currencyService;
    }

    @Override
    public ResponseEntity<List<Currency>> getAllCurrencies() {
        List<Currency> currencies = currencyService.findAll().stream()
                .map(CurrencyRestController::toDto)
                .toList();
        return ResponseEntity.ok(currencies);
    }

    @Override
    public ResponseEntity<Currency> getCurrencyById(Long id) {
        return currencyService.findById(id)
                .map(CurrencyRestController::toDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Currency> createCurrency(CreateCurrencyRequest request) {
        com.tradechainlab.models.Currency created = currencyService.create(
                request.getCode(),
                request.getName(),
                request.getType().getValue(),
                request.getIconUrl(),
                request.getMinAmount()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(created));
    }

    @Override
    public ResponseEntity<Currency> updateCurrency(Long id, UpdateCurrencyRequest request) {
        return currencyService.update(id, request.getCode(), request.getName(),
                        request.getType().getValue(), request.getIconUrl(), request.getMinAmount())
                .map(CurrencyRestController::toDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Void> deleteCurrency(Long id) {
        return currencyService.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    private static Currency toDto(com.tradechainlab.models.Currency entity) {
        Currency dto = new Currency();
        dto.setId(entity.getId());
        dto.setCode(entity.getCode());
        dto.setName(entity.getName());
        dto.setType(Currency.TypeEnum.fromValue(entity.getType().name()));
        dto.setIconUrl(entity.getIconUrl());
        dto.setMinAmount(entity.getMinAmount());
        return dto;
    }
}