package com.example.bankservice.controller;

import com.example.bankservice.model.Client;
import com.example.bankservice.util.Constants;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.camunda.bpm.engine.ProcessEngine;
import org.camunda.bpm.engine.ProcessEngines;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * REST controller to start the main banking process via HTTP POST endpoint.
 * Provides endpoints to initiate the main deposit/credit process flow.
 */
@RestController
@RequestMapping("/bank")
@Slf4j
public class BankController {

    /**
     * Starts the main bank process with a business key.
     * The process will go through: going to bank -> queue machine -> deposit/credit -> going home
     *
     * @param businessKey unique business key for the process instance
     * @return ResponseEntity with success message or error
     */
    @PostMapping("/start/{businessKey}")
    public ResponseEntity<String> startBankProcess(@PathVariable String businessKey) {
        log.info(String.format("Starting banking process with business key: %s", businessKey));

        // Validate business key
        if (StringUtils.isEmpty(businessKey)) {
            return ResponseEntity.badRequest()
                    .body("Business key cannot be null or empty");
        }

        // Get the process engine and runtime service
        ProcessEngine processEngine = ProcessEngines.getDefaultProcessEngine();

        // Start the main deposit credit process with client variable
        processEngine.getRuntimeService()
                .createProcessInstanceByKey(Constants.MAIN_DEPOSIT_CREDIT_PROCESS)
                .businessKey(businessKey)
                .setVariables(prepareVariables(Constants.DMITRI))
                .execute();

        return ResponseEntity.ok(
                String.format("Banking process with business key: %s has started", businessKey)
        );
    }

    /**
     * Starts the main bank process with a specific test client.
     * Allows testing different scenarios (client with passport, without passport, etc.)
     *
     * @param businessKey unique business key for the process instance
     * @param clientType type of test client to use (dmitri, tick, anna, wanted, blacklisted)
     * @return ResponseEntity with success message or error
     */
    @PostMapping("/start/{businessKey}/client/{clientType}")
    public ResponseEntity<String> startBankProcessWithClient(
            @PathVariable String businessKey,
            @PathVariable String clientType) {
        log.info(String.format("Starting banking process with business key: %s and client type: %s",
                businessKey, clientType));

        // Validate business key
        if (StringUtils.isEmpty(businessKey)) {
            return ResponseEntity.badRequest()
                    .body("Business key cannot be null or empty");
        }

        // Select client based on type
        Client client = selectClient(clientType);
        if (client == null) {
            return ResponseEntity.badRequest()
                    .body(String.format("Unknown client type: %s. Available types: dmitri, tick, anna, wanted, blacklisted",
                            clientType));
        }

        // Get the process engine and runtime service
        ProcessEngine processEngine = ProcessEngines.getDefaultProcessEngine();

        // Start the main deposit credit process with selected client
        processEngine.getRuntimeService()
                .createProcessInstanceByKey(Constants.MAIN_DEPOSIT_CREDIT_PROCESS)
                .businessKey(businessKey)
                .setVariables(prepareVariables(client))
                .execute();

        return ResponseEntity.ok(
                String.format("Banking process with business key: %s has started for client: %s %s",
                        businessKey, client.getName(), client.getSurname())
        );
    }

    /**
     * Prepares the initial variables map for the process.
     *
     * @param client the client to set as the initial variable
     * @return map of process variables
     */
    private Map<String, Object> prepareVariables(Client client) {
        Map<String, Object> variableMap = new HashMap<>();
        variableMap.put(Constants.VAR_CLIENT, client);
        return variableMap;
    }

    /**
     * Selects a test client based on the client type parameter.
     *
     * @param clientType the type of client to select
     * @return the selected Client or null if type is unknown
     */
    private Client selectClient(String clientType) {
        if (clientType == null) {
            return null;
        }

        return switch (clientType.toLowerCase()) {
            case "dmitri" -> Constants.DMITRI;
            case "tick" -> Constants.TICK;           // No passport - will trigger error
            case "anna" -> Constants.ANNA;            // Rich client
            case "wanted" -> Constants.WANTED_CLIENT; // Wanted by police
            case "blacklisted" -> Constants.BLACKLISTED_CLIENT;
            default -> null;
        };
    }
}
