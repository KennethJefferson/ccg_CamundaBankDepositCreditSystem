package com.example.bankservice.service;

import com.example.bankservice.model.Client;
import com.example.bankservice.model.Passport;
import com.example.bankservice.util.Constants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * Implementation of validation service.
 * Provides validation checks for police wanted list, bank blacklist, and passport validity.
 * In a real application, these checks would query external systems or databases.
 */
@Service
@Slf4j
public class ValidationServiceImpl implements ValidationService {

    /**
     * Check if client is wanted by police.
     * Compares client information against the police wanted list from Constants.
     *
     * @param client the client to validate
     * @return true if client is wanted by police, false otherwise
     */
    @Override
    public boolean isClientWantedByPolice(Client client) {
        log.info("Checking if client {} {} is wanted by police", client.getName(), client.getSurname());

        List<Client> policeWantedList = Constants.POLICE_WANTED_CLIENTS;

        boolean isWanted = policeWantedList.stream()
                .anyMatch(info -> matchesClientInfo(info, client));

        if (isWanted) {
            log.warn("Client {} {} IS WANTED by police!", client.getName(), client.getSurname());
        } else {
            log.info("Client {} {} is NOT wanted by police", client.getName(), client.getSurname());
        }

        return isWanted;
    }

    /**
     * Check if client is in the bank's blacklist.
     * Compares client information against the bank blacklist from Constants.
     *
     * @param client the client to validate
     * @return true if client is in blacklist, false otherwise
     */
    @Override
    public boolean isClientInBlacklist(Client client) {
        log.info("Checking if client {} {} is in bank blacklist", client.getName(), client.getSurname());

        List<Client> bankBlacklist = Constants.BANK_BLACKLIST_CLIENTS;

        boolean isBlacklisted = bankBlacklist.stream()
                .anyMatch(info -> matchesClientInfo(info, client));

        if (isBlacklisted) {
            log.warn("Client {} {} IS IN bank blacklist!", client.getName(), client.getSurname());
        } else {
            log.info("Client {} {} is NOT in bank blacklist", client.getName(), client.getSurname());
        }

        return isBlacklisted;
    }

    /**
     * Check if client's passport is valid.
     * Validates that the passport valid-from date is before today
     * and valid-to date is after today.
     *
     * @param client the client to validate
     * @return true if passport is valid, false otherwise
     */
    @Override
    public boolean isValidPassport(Client client) {
        log.info("Checking passport validity for client {} {}", client.getName(), client.getSurname());

        Passport passport = client.getPassport();

        if (passport == null) {
            log.warn("Client {} {} has no passport!", client.getName(), client.getSurname());
            return false;
        }

        LocalDate today = LocalDate.now();

        // Check if passport validFrom is before today and validTo is after today
        boolean isValid = passport.getValidFrom().isBefore(today)
                && passport.getValidTo().isAfter(today);

        if (isValid) {
            log.info("Passport for client {} {} is VALID (from {} to {})",
                    client.getName(), client.getSurname(),
                    passport.getValidFrom(), passport.getValidTo());
        } else {
            log.warn("Passport for client {} {} is INVALID (from {} to {})",
                    client.getName(), client.getSurname(),
                    passport.getValidFrom(), passport.getValidTo());
        }

        return isValid;
    }

    /**
     * Compare client information from list with arriving client.
     * Matches by name, surname, birth date, and passport identical number.
     *
     * @param info the client info from list (police/blacklist)
     * @param client the arriving client to compare against
     * @return true if client info matches, false otherwise
     */
    private boolean matchesClientInfo(Client info, Client client) {
        if (info.getPassport() == null || client.getPassport() == null) {
            return false;
        }

        return info.getName().equals(client.getName())
                && info.getSurname().equals(client.getSurname())
                && info.getPassport().getBirthDate().equals(client.getPassport().getBirthDate())
                && info.getPassport().getIdenticalNumber().equals(client.getPassport().getIdenticalNumber());
    }
}
