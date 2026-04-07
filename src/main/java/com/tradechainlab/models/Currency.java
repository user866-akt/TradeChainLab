package com.tradechainlab.models;

import com.tradechainlab.models.enums.CurrencyType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@Entity
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Table(name = "currencies", indexes = {
        @Index(name = "idx_currencies_code", columnList = "code")
})
public class Currency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String code;

    @Column(nullable = false, length = 50)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private CurrencyType type = CurrencyType.CRYPTO;

    @Column(length = 255)
    private String iconUrl;

    @Column(name = "min_amount", precision = 36, scale = 8)
    @Builder.Default
    private BigDecimal minAmount = new BigDecimal("0.000001");

    public boolean isCrypto() {
        return type == CurrencyType.CRYPTO;
    }

    public boolean isFiat() {
        return type == CurrencyType.FIAT;
    }
}
