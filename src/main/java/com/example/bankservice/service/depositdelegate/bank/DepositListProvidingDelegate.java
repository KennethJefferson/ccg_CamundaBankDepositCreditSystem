package com.example.bankservice.service.depositdelegate.bank;

import com.example.bankservice.model.Deposit;
import com.example.bankservice.util.Constants;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Delegate that provides list of available bank deposits to execution.
 * This delegate is called by the bank worker to show available deposits to the client.
 * The client can then choose which deposit they want to open.
 */
@Component("depositListProvidingDelegate")
@Slf4j
public class DepositListProvidingDelegate implements JavaDelegate {

    /**
     * Executes the deposit list providing logic.
     * Creates a list of available bank deposits and sets it to the execution variable.
     *
     * @param execution the delegate execution context
     * @throws Exception if any error occurs during execution
     */
    @Override
    public void execute(DelegateExecution execution) throws Exception {
        log.info("The DepositListProvidingDelegate has started");

        // Get the list of available deposits from constants
        List<Deposit> depositList = Constants.ALL_DEPOSITS;

        log.info(String.format("Providing %d deposits to the client:", depositList.size()));
        for (Deposit deposit : depositList) {
            log.info(String.format("  - %s (%s): %.2f%% rate, %d months, min: %s, max: %s",
                    deposit.getName(),
                    deposit.getCurrency(),
                    deposit.getRate(),
                    deposit.getTermMonths(),
                    deposit.getMinAmount(),
                    deposit.getMaxAmount()));
        }

        // Set the deposit list to execution variable for user task to display
        execution.setVariable(Constants.VAR_DEPOSIT_LIST, depositList);

        log.info("The DepositListProvidingDelegate has finished - deposit list set to execution");
    }
}
