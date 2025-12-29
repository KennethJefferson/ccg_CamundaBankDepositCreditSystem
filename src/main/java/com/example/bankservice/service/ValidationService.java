package com.example.bankservice.service;

import com.example.bankservice.model.Client;

/**
 * Interface for client validation methods.
 * Provides validation checks for police wanted list, bank blacklist, and passport validity.
 */
public interface ValidationService {

    /**
     * Check if client is wanted by police.
     * Compares client information against the police wanted list.
     *
     * @param client the client to validate
     * @return true if client is wanted by police, false otherwise
     */
    boolean isClientWantedByPolice(Client client);

    /**
     * Check if client is in the bank's blacklist.
     * Compares client information against the bank blacklist.
     *
     * @param client the client to validate
     * @return true if client is in blacklist, false otherwise
     */
    boolean isClientInBlacklist(Client client);

    /**
     * Check if client's passport is valid.
     * Validates that the passport valid-from date is before today
     * and valid-to date is after today.
     *
     * @param client the client to validate
     * @return true if passport is valid, false otherwise
     */
    boolean isValidPassport(Client client);
}
