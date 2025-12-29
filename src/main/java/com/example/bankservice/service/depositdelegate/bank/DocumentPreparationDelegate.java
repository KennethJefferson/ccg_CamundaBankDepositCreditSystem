package com.example.bankservice.service.depositdelegate.bank;

import com.example.bankservice.model.Client;
import com.example.bankservice.model.Deposit;
import com.example.bankservice.model.DepositContract;
import com.example.bankservice.model.Passport;
import com.example.bankservice.util.Constants;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Delegate to prepare deposit contract with client and deposit data.
 * This service task:
 * 1. Checks if the chosen deposit is present in the bank's list of deposits
 * 2. Obtains a blank deposit contract
 * 3. Fills the contract with client data and deposit information
 * 4. Sets the prepared contract to execution for client signing
 *
 * From the transcript:
 * "In this service task we have to check if choosing by client deposit is present in the bank's list of deposits
 * Get an empty contract and fill deposit contract by client data"
 */
@Component("documentPreparationDelegate")
@Slf4j
public class DocumentPreparationDelegate implements JavaDelegate {

    /**
     * Variable name for the deposit name chosen by client
     */
    private static final String VAR_DEPOSIT_NAME = "depositName";

    /**
     * Variable name for the prepared deposit contract
     */
    private static final String VAR_PREPARED_DEPOSIT_CONTRACT = "preparedDepositContract";

    /**
     * Executes the document preparation logic.
     * Validates chosen deposit, creates blank contract, fills with data.
     *
     * @param execution the delegate execution context
     * @throws Exception if any error occurs during execution
     */
    @Override
    public void execute(DelegateExecution execution) throws Exception {
        log.info("The DocumentPreparationDelegate has started");

        // Obtain client variable from execution
        Client client = (Client) execution.getVariable(Constants.VAR_CLIENT);
        log.info("Preparing deposit contract for client: {} {}", client.getName(), client.getSurname());

        // Obtain the deposit name chosen by client from the user task
        String depositName = (String) execution.getVariable(VAR_DEPOSIT_NAME);
        log.info("Client has chosen deposit with name: {}", depositName);

        // Obtain list of bank deposits
        @SuppressWarnings("unchecked")
        List<Deposit> bankDeposits = (List<Deposit>) execution.getVariable(Constants.VAR_BANK_DEPOSITS);

        // If bankDeposits is null, use the default from Constants
        if (bankDeposits == null) {
            bankDeposits = Constants.BANK_DEPOSITS;
            log.info("Using default bank deposits list with {} deposits", bankDeposits.size());
        }

        // Check if chosen deposit is in the list of bank deposits
        Deposit chosenDeposit = bankDeposits.stream()
                .filter(deposit -> deposit.getName().equals(depositName))
                .findAny()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Deposit with name '" + depositName + "' does not present in bank deposits list"));

        log.info("Found deposit in bank list: {} with rate {}%",
                chosenDeposit.getName(), chosenDeposit.getRate());

        // Obtain blank deposit contract (TODO: call to database for deposit contract obtaining)
        DepositContract blankContract = createBlankDepositContract();

        // Fill deposit contract with client and deposit data
        DepositContract preparedContract = fillDepositContract(blankContract, chosenDeposit, client);
        log.info("Deposit contract prepared successfully with ID: {}", preparedContract.getContractId());

        // Set the prepared contract to execution for client to sign
        execution.setVariable(VAR_PREPARED_DEPOSIT_CONTRACT, preparedContract);
        log.info("Prepared deposit contract has been set to execution");

        log.info("The DocumentPreparationDelegate has finished successfully");
    }

    /**
     * Creates a blank deposit contract.
     * In production, this would be retrieved from database.
     *
     * @return a new blank DepositContract
     */
    private DepositContract createBlankDepositContract() {
        // TODO: call to database for deposit contract obtaining
        return DepositContract.builder().build();
    }

    /**
     * Fills the deposit contract with client and deposit data.
     *
     * @param blankContract the blank contract to fill
     * @param chosenDeposit the deposit chosen by client
     * @param client the client data
     * @return the filled deposit contract
     */
    private DepositContract fillDepositContract(DepositContract blankContract,
                                                 Deposit chosenDeposit,
                                                 Client client) {
        // Obtain passport from client for contract data
        Passport passport = client.getPassport();

        // Set contract ID
        blankContract.setContractId(UUID.randomUUID().toString());

        // Set deposit information
        blankContract.setDeposit(chosenDeposit);

        // Set dates - open date is today, close date depends on deposit term
        LocalDate openDate = LocalDate.now();
        LocalDate closeDate = openDate.plusMonths(chosenDeposit.getTermMonths());
        blankContract.setStartDate(openDate);
        blankContract.setEndDate(closeDate);

        // Set client data
        blankContract.setClient(client);

        // Set minimum amount from deposit
        blankContract.setAmount(chosenDeposit.getMinAmount());

        // Set contract status
        blankContract.setStatus("PENDING_SIGNATURE");

        // Set signed date (will be updated when actually signed)
        blankContract.setSignedDate(null);

        log.info("Contract filled: ID={}, Deposit={}, Term={} months, OpenDate={}, CloseDate={}, Client={} {}",
                blankContract.getContractId(),
                chosenDeposit.getName(),
                chosenDeposit.getTermMonths(),
                openDate,
                closeDate,
                passport.getName(),
                passport.getSurname());

        return blankContract;
    }
}
