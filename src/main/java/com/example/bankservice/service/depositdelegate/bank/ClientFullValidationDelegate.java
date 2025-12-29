package com.example.bankservice.service.depositdelegate.bank;

import com.example.bankservice.model.Client;
import com.example.bankservice.service.ValidationService;
import com.example.bankservice.util.Constants;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.AccessLevel;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

/**
 * Delegate for full validation - police, blacklist, and passport validity.
 * This comprehensive validation is used for new bank customers.
 *
 * Full validation includes:
 * 1. Check if client is wanted by police
 * 2. Check if client is in bank blacklist
 * 3. Check if client passport is valid
 *
 * All checks must pass for the client to be marked as valid.
 */
@Component("clientFullValidationDelegate")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ClientFullValidationDelegate implements JavaDelegate {

    /**
     * Variable name for storing whether user is valid
     */
    private static final String IS_VALID_USER = "isValidUser";

    /**
     * Variable name for storing whether client is criminal
     */
    private static final String IS_CRIMINAL = "isCriminal";

    /**
     * Variable name for storing whether client is blacklisted
     */
    private static final String IS_BLACKLISTED = "isBlacklisted";

    /**
     * Variable name for storing whether passport is valid
     */
    private static final String IS_PASSPORT_VALID = "isPassportValid";

    /**
     * Validation service for all validation checks
     */
    ValidationService validationService;

    /**
     * Executes the full validation logic.
     * Performs all three validation checks for new customers:
     * 1. Police wanted check
     * 2. Bank blacklist check
     * 3. Passport validity check
     *
     * Sets the isValidUser variable in execution - true only if all checks pass.
     *
     * @param execution the delegate execution context
     * @throws Exception if any error occurs during execution
     */
    @Override
    public void execute(DelegateExecution execution) throws Exception {
        log.info("The ClientFullValidationDelegate has started");

        // Obtain client from execution
        Client client = (Client) execution.getVariable(Constants.VAR_CLIENT);

        log.info("Performing FULL validation for new client: {} {}",
                client.getName(), client.getSurname());

        // 1. Check if client is wanted by police
        log.info("Step 1: Checking if client is wanted by police...");
        boolean isCriminal = validationService.isClientWantedByPolice(client);
        execution.setVariable(IS_CRIMINAL, isCriminal);

        // 2. Check if client is in bank blacklist
        log.info("Step 2: Checking if client is in bank blacklist...");
        boolean isBlacklisted = validationService.isClientInBlacklist(client);
        execution.setVariable(IS_BLACKLISTED, isBlacklisted);

        // 3. Check if client passport is valid
        log.info("Step 3: Checking if client passport is valid...");
        boolean isPassportValid = validationService.isValidPassport(client);
        execution.setVariable(IS_PASSPORT_VALID, isPassportValid);

        // Determine overall validation result
        // User is valid only if NOT criminal, NOT blacklisted, and passport IS valid
        boolean isValidUser = !isCriminal && !isBlacklisted && isPassportValid;

        // Log validation result details
        log.info("=== Full Validation Results for {} {} ===", client.getName(), client.getSurname());
        log.info("  - Wanted by police: {} (must be false)", isCriminal);
        log.info("  - In blacklist: {} (must be false)", isBlacklisted);
        log.info("  - Passport valid: {} (must be true)", isPassportValid);
        log.info("  => OVERALL RESULT: {}", isValidUser ? "PASSED" : "FAILED");

        if (!isValidUser) {
            log.warn("Client {} {} FAILED full validation!", client.getName(), client.getSurname());
            if (isCriminal) {
                log.warn("  Reason: Client is wanted by police");
            }
            if (isBlacklisted) {
                log.warn("  Reason: Client is in bank blacklist");
            }
            if (!isPassportValid) {
                log.warn("  Reason: Client passport is not valid");
            }
        } else {
            log.info("Client {} {} PASSED full validation successfully!",
                    client.getName(), client.getSurname());
        }

        // Set the final validation result
        execution.setVariable(IS_VALID_USER, isValidUser);

        log.info("The ClientFullValidationDelegate has finished - isValidUser: {}", isValidUser);
    }
}
