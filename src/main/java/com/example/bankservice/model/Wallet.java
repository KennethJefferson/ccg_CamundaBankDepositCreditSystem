package com.example.bankservice.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.AccessLevel;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Wallet model containing money count.
 * Used to track client's available funds for transactions like taxi payments.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Wallet implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Amount of money in the wallet.
     * Uses BigDecimal for precise monetary calculations.
     */
    BigDecimal moneyCount;
}
