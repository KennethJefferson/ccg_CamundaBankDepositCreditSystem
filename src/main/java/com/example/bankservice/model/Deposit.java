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
 * Bank deposit model with terms, rates, and currency info.
 * Represents a deposit product offered by the bank.
 *
 * TODO: Full implementation in later chunks
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Deposit implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Unique identifier for the deposit product
     */
    String id;

    /**
     * Name of the deposit product
     */
    String name;

    /**
     * Currency of the deposit (e.g., USD, EUR)
     */
    String currency;

    /**
     * Interest rate for the deposit
     */
    BigDecimal rate;

    /**
     * Term of the deposit in months
     */
    Integer termMonths;

    /**
     * Minimum amount for the deposit
     */
    BigDecimal minAmount;

    /**
     * Maximum amount for the deposit
     */
    BigDecimal maxAmount;

    /**
     * Description of the deposit product
     */
    String description;
}
