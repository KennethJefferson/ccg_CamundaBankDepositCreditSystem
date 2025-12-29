package com.example.bankservice.service.depositdelegate.bank;

import com.example.bankservice.util.Constants;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Delegate to count deposit selection attempts and throw error when limit exceeded.
 * This delegate:
 * 1. Increments the count of deposit choosing attempts
 * 2. Checks if count equals or exceeds the bank deposits list size
 * 3. Throws BpmnError when limit is exceeded
 * 4. Saves the count to execution variable
 *
 * From the transcript:
 * "we just have to create some count and do a logic for incrementation this count.
 * In case the count will exceed the size of deposit lists of bank deposit,
 * we should throw exception no more deposit to open."
 *
 * Comments from schema:
 * - Increase count of deposit choosing
 * - Check if count is equal to deposit list size
 * - Save count to execution variable
 */
@Component("depositChoosingCountDelegate")
@Slf4j
public class DepositChoosingCountDelegate implements JavaDelegate {

    /**
     * BPMN error code thrown when no more deposits available to choose.
     * This error is caught by error boundary event and handled.
     */
    private static final String NO_MORE_DEPOSITS_TO_OPEN = "noMoreDepositsToOpen";

    /**
     * Executes the deposit choosing count logic.
     * Increments count and throws error if limit exceeded.
     *
     * @param execution the delegate execution context
     * @throws Exception if any error occurs during execution
     */
    @Override
    public void execute(DelegateExecution execution) throws Exception {
        log.info("The DepositChoosingCountDelegate has started");

        // Try to get existing deposit choosing count from execution
        // If null (first time), set to 1
        Long depositChoosingCount = Optional.ofNullable(
                (Long) execution.getVariable(Constants.VAR_DEPOSIT_CHOOSING_COUNT))
                .orElse(1L);

        log.info("Current deposit choosing count: {}", depositChoosingCount);

        // Get bank deposits size (number of available deposits)
        int bankDepositsSize = Constants.BANK_DEPOSITS.size();
        log.info("Bank deposits list size: {}", bankDepositsSize);

        // Check if deposit choosing count equals bank deposits size
        // If so, client has tried all deposits and we should throw error
        if (depositChoosingCount >= bankDepositsSize) {
            log.warn("Deposit choosing count ({}) has reached or exceeded bank deposits size ({}). " +
                    "Throwing BpmnError: {}", depositChoosingCount, bankDepositsSize, NO_MORE_DEPOSITS_TO_OPEN);
            throw new BpmnError(NO_MORE_DEPOSITS_TO_OPEN,
                    "The count of chances to deposit choosing is greater than the number of bank deposits");
        }

        // Increment count of deposit choosing
        depositChoosingCount++;
        log.info("Incremented deposit choosing count to: {}", depositChoosingCount);

        // Set incremented count to execution variable
        execution.setVariable(Constants.VAR_DEPOSIT_CHOOSING_COUNT, depositChoosingCount);
        log.info("Deposit choosing count saved to execution");

        log.info("The DepositChoosingCountDelegate has finished successfully");
    }
}
