package com.example.bankservice.service.depositdelegate.bank;

import com.example.bankservice.model.Client;
import com.example.bankservice.model.DepositContract;
import com.example.bankservice.util.Constants;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Delegate to verify client has enough money for deposit replenishment.
 * This service task checks if the client has sufficient funds in their wallet
 * to meet the minimum deposit requirement.
 *
 * From the transcript:
 * "In this service task we have to check if client has enough money to replenish deposit.
 * And in case not, we should throw an exception not enough money."
 *
 * Process flow:
 * 1. Obtain client variable from execution
 * 2. Obtain prepared deposit contract with filled minimal sum
 * 3. Compare client's wallet money with deposit minimal sum
 * 4. If not enough money, throw BpmnError "notEnoughMoney"
 */
@Component("depositReplenishmentDelegate")
@Slf4j
public class DepositReplenishmentDelegate implements JavaDelegate {

    /**
     * Variable name for the prepared deposit contract
     */
    private static final String VAR_PREPARED_DEPOSIT_CONTRACT = "preparedDepositContract";

    /**
     * BPMN error name when client doesn't have enough money
     * From transcript: "not enough money" exception
     */
    public static final String NOT_ENOUGH_MONEY_ERROR = "notEnoughMoney";

    /**
     * Executes the deposit replenishment validation.
     * Checks if the client has enough money in wallet to replenish the deposit.
     *
     * @param execution the delegate execution context
     * @throws Exception if any error occurs during execution
     */
    @Override
    public void execute(DelegateExecution execution) throws Exception {
        log.info("The DepositReplenishmentDelegate has started");

        // Obtain client variable from execution
        Client client = (Client) execution.getVariable(Constants.VAR_CLIENT);
        log.info("Checking deposit replenishment for client: {} {}",
                client.getName(), client.getSurname());

        // Obtain prepared deposit contract with filled minimal sum
        DepositContract preparedDepositContract = (DepositContract) execution
                .getVariable(VAR_PREPARED_DEPOSIT_CONTRACT);
        log.info("Prepared deposit contract obtained: {}", preparedDepositContract.getContractId());

        // Check if client has enough money to replenish deposit
        if (!isClientHasEnoughMoney(client, preparedDepositContract)) {
            log.warn("Client {} {} does not have enough money to replenish deposit. " +
                    "Wallet: {}, Required: {}",
                    client.getName(),
                    client.getSurname(),
                    client.getWallet().getMoneyCount(),
                    preparedDepositContract.getAmount());

            throw new BpmnError(NOT_ENOUGH_MONEY_ERROR,
                    "Client does not have enough money to deposit opening");
        }

        log.info("Client has sufficient funds. Wallet: {}, Minimum required: {}",
                client.getWallet().getMoneyCount(),
                preparedDepositContract.getAmount());

        log.info("The DepositReplenishmentDelegate has finished successfully");
    }

    /**
     * Checks if the client has enough money in their wallet to replenish the deposit.
     * Compares wallet money count with the deposit contract's minimum amount.
     *
     * From the transcript:
     * "Get wallet get money count... and prepare deposit contract has filled minimal sum.
     * So get minimal sum. And we have to return the comparing of these two values.
     * Money on wallet compare to deposit minimal sum. Should be more or equal to zero.
     * Since we are comparing two big decimal values."
     *
     * @param client the client with wallet information
     * @param depositContract the deposit contract with minimum sum requirement
     * @return true if client has enough money, false otherwise
     */
    private boolean isClientHasEnoughMoney(Client client, DepositContract depositContract) {
        // Get money count from client's wallet
        BigDecimal moneyOnWallet = client.getWallet().getMoneyCount();

        // Get minimal sum from prepared deposit contract
        BigDecimal depositMinimalSum = depositContract.getAmount();

        // Compare: money on wallet should be >= deposit minimal sum
        // compareTo returns: negative if less, zero if equal, positive if greater
        return moneyOnWallet.compareTo(depositMinimalSum) >= 0;
    }
}
