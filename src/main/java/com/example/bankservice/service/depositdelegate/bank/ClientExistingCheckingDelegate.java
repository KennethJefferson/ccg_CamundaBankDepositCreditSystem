package com.example.bankservice.service.depositdelegate.bank;

import com.example.bankservice.model.Client;
import com.example.bankservice.model.Passport;
import com.example.bankservice.util.Constants;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Delegate to check if client is already a bank customer by passport matching.
 * This delegate is called after the client selects a deposit to determine
 * whether full or particular validation is required.
 *
 * If the client is an existing bank customer, only particular validation is needed.
 * If the client is new, full validation must be performed.
 */
@Component("clientExistingCheckingDelegate")
@Slf4j
public class ClientExistingCheckingDelegate implements JavaDelegate {

    /**
     * Variable name for storing whether user is existing client
     */
    private static final String IS_EXISTING_USER = "isExistingUser";

    /**
     * Executes the client existing check logic.
     * Compares the client's passport information against the bank's existing clients database.
     * Sets the isExistingUser variable in execution.
     *
     * @param execution the delegate execution context
     * @throws Exception if any error occurs during execution
     */
    @Override
    public void execute(DelegateExecution execution) throws Exception {
        log.info("The ClientExistingCheckingDelegate has started");

        // Obtain client and passport from execution
        Client client = (Client) execution.getVariable(Constants.VAR_CLIENT);
        Passport passport = client.getPassport();

        // Get bank's existing clients information
        // TODO: In production, obtain the list of clients from database
        List<Passport> bankClientsInfo = Constants.BANK_EXISTING_CLIENTS_PASSPORTS;

        // Check if passport matches any existing client
        boolean isExistingUser = bankClientsInfo.stream()
                .anyMatch(info -> matchesClientInfo(info, passport));

        // Log the result
        if (isExistingUser) {
            log.info(String.format("The user with name %s is already client of our bank",
                    client.getName()));
        } else {
            log.info(String.format("The user with name %s is not yet client of our bank",
                    client.getName()));
        }

        // Set result to execution variable
        execution.setVariable(IS_EXISTING_USER, isExistingUser);

        log.info("The ClientExistingCheckingDelegate has finished - isExistingUser: {}", isExistingUser);
    }

    /**
     * Compare passport information from bank records with client's passport.
     * Matches by identical number, name, surname, and birth date.
     *
     * @param info the passport info from bank records
     * @param passport the client's passport to compare
     * @return true if passport info matches, false otherwise
     */
    private boolean matchesClientInfo(Passport info, Passport passport) {
        return info.getIdenticalNumber().equals(passport.getIdenticalNumber())
                && info.getName().equals(passport.getName())
                && info.getSurname().equals(passport.getSurname())
                && info.getBirthDate().equals(passport.getBirthDate());
    }
}
