package com.example.bankservice.service.waydelegate;

import com.example.bankservice.model.Client;
import com.example.bankservice.util.Constants;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Java delegate for taxi payment - deducts taxi cost from client wallet.
 * This delegate is invoked when the client chooses to take a taxi to the bank.
 * It calculates the remaining money after paying for the taxi.
 */
@Component("taxiPaymentDelegate")
@Slf4j
public class TaxiPaymentDelegate implements JavaDelegate {

    /**
     * Executes the taxi payment logic.
     * Obtains the client and taxi cost from execution variables,
     * subtracts the cost from the client's wallet, and updates the client variable.
     *
     * @param execution the delegate execution context
     * @throws Exception if any error occurs during execution
     */
    @Override
    public void execute(DelegateExecution execution) throws Exception {
        log.info("The TaxiPaymentDelegate has started");

        // Obtain client variable from execution
        Client client = (Client) execution.getVariable(Constants.VAR_CLIENT);

        // Obtain taxi cost variable from execution (sent from previous user task form)
        String taxiCost = (String) execution.getVariable(Constants.VAR_TAXI_COST);

        // Calculate remaining money after taxi payment
        BigDecimal moneyOnWallet = client.getWallet().getMoneyCount()
                .subtract(new BigDecimal(taxiCost));

        log.info(String.format("Client %s has paid for the taxi about %s. Remaining balance: %s",
                client.getName(), taxiCost, moneyOnWallet));

        // Update client's wallet with new money count
        client.getWallet().setMoneyCount(moneyOnWallet);

        // Set updated client back to execution for next tasks
        execution.setVariable(Constants.VAR_CLIENT, client);

        log.info("The TaxiPaymentDelegate has finished");
    }
}
