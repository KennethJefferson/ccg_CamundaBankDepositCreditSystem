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
import java.time.LocalDate;

/**
 * Deposit contract model filled with client and deposit data.
 * Represents a signed contract between the bank and a client for a deposit.
 *
 * TODO: Full implementation in later chunks
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DepositContract implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Unique identifier for the contract
     */
    String contractId;

    /**
     * Client who signed the contract
     */
    Client client;

    /**
     * Deposit product associated with the contract
     */
    Deposit deposit;

    /**
     * Amount deposited by the client
     */
    BigDecimal amount;

    /**
     * Date when the contract was signed
     */
    LocalDate signedDate;

    /**
     * Start date of the deposit term
     */
    LocalDate startDate;

    /**
     * End date of the deposit term
     */
    LocalDate endDate;

    /**
     * Status of the contract (e.g., ACTIVE, CLOSED, PENDING)
     */
    String status;
}
