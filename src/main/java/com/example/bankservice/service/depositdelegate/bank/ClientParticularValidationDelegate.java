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
 * Delegate for particular validation - checks if client wanted by police.
 * This simplified validation is used for existing bank customers.
 *
 * Particular validation includes:
 * 1. Check if client is wanted by police
 *
 * If client passes, they are marked as valid user.
 * If client fails, they are marked as invalid user.
 */
@Component("clientParticularValidationDelegate")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ClientParticularValidationDelegate implements JavaDelegate {

    /**
     * Variable name for storing whether user is valid
     */
    private static final String IS_VALID_USER = "isValidUser";

    /**
     * Variable name for storing whether client is criminal
     */
    private static final String IS_CRIMINAL = "isCriminal";

    /**
     * Validation service for checking police wanted list
     */
    ValidationService validationService;

    /**
     * Executes the particular validation logic.
     * Checks only if the client is wanted by police (for existing customers).
     * Sets the isValidUser variable in execution.
     *
     * @param execution the delegate execution context
     * @throws Exception if any error occurs during execution
     */
    @Override
    public void execute(DelegateExecution execution) throws Exception {
        log.info("The ClientParticularValidationDelegate has started");

        // Obtain client from execution
        Client client = (Client) execution.getVariable(Constants.VAR_CLIENT);

        log.info("Performing particular validation for existing client: {} {}",
                client.getName(), client.getSurname());

        // Check if client is wanted by police
        boolean isCriminal = validationService.isClientWantedByPolice(client);

        // Set isCriminal variable for potential use later
        execution.setVariable(IS_CRIMINAL, isCriminal);

        // Determine if user is valid (not a criminal)
        if (isCriminal) {
            log.warn("Client {} {} FAILED particular validation - wanted by police!",
                    client.getName(), client.getSurname());
            execution.setVariable(IS_VALID_USER, false);
        } else {
            log.info("Client {} {} PASSED particular validation",
                    client.getName(), client.getSurname());
            execution.setVariable(IS_VALID_USER, true);
        }

        log.info("The ClientParticularValidationDelegate has finished - isValidUser: {}", !isCriminal);
    }
}
