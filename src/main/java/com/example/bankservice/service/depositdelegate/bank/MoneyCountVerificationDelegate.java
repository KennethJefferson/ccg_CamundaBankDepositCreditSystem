package com.example.bankservice.service.depositdelegate.bank;

import com.example.bankservice.model.DepositContract;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Delegate to verify the money count provided by client for deposit replenishment.
 * This service task validates that the amount of money the client wants to deposit
 * meets the minimum requirement of the deposit contract.
 *
 * From the transcript:
 * "In the next service task the bank worker should check the account of money
 * relayed by client and in case this money is not enough to deposit obtaining
 * will thrown exception. In success pass in case the money the count of money
 * is sufficient then the signal will thrown."
 *
 * Process flow:
 * 1. Obtain paid money from user task form (paidMoney variable)
 * 2. Obtain prepared deposit contract with minimal sum
 * 3. Compare paid money with deposit minimal sum
 * 4. If not enough, throw BpmnError
 * 5. If sufficient, log success and continue (signal will be thrown)
 */
@Component("moneyCountVerificationDelegate")
@Slf4j
public class MoneyCountVerificationDelegate implements JavaDelegate {

    /**
     * Variable name for the money amount entered by client in user task
     */
    private static final String VAR_PAID_MONEY = "paidMoney";

    /**
     * Variable name for the prepared deposit contract
     */
    private static final String VAR_PREPARED_DEPOSIT_CONTRACT = "preparedDepositContract";

    /**
     * BPMN error name when transferred money is not sufficient
     */
    public static final String NOT_ENOUGH_MONEY_ERROR = "notEnoughMoney";

    /**
     * Executes the money count verification.
     * Validates that the client has provided sufficient funds for the deposit.
     *
     * @param execution the delegate execution context
     * @throws Exception if any error occurs during execution
     */
    @Override
    public void execute(DelegateExecution execution) throws Exception {
        log.info("The MoneyCountVerificationDelegate has started");

        // Obtain the paid money from user task form
        Object paidMoneyObj = execution.getVariable(VAR_PAID_MONEY);
        BigDecimal paidMoney;

        // Handle different number types that might come from the form
        if (paidMoneyObj instanceof BigDecimal) {
            paidMoney = (BigDecimal) paidMoneyObj;
        } else if (paidMoneyObj instanceof Number) {
            paidMoney = BigDecimal.valueOf(((Number) paidMoneyObj).doubleValue());
        } else {
            paidMoney = new BigDecimal(paidMoneyObj.toString());
        }

        log.info("Paid money by client: {}", paidMoney);

        // Obtain prepared deposit contract
        DepositContract preparedDepositContract = (DepositContract) execution
                .getVariable(VAR_PREPARED_DEPOSIT_CONTRACT);
        BigDecimal minimalSumToReplenish = preparedDepositContract.getAmount();

        log.info("Minimal sum to replenish deposit: {}", minimalSumToReplenish);

        // Check if transferred money is sufficient
        if (!isTransferredMoneySufficient(paidMoney, minimalSumToReplenish)) {
            log.warn("Transferred money sum {} is NOT sufficient. Minimum required: {}",
                    paidMoney, minimalSumToReplenish);

            throw new BpmnError(NOT_ENOUGH_MONEY_ERROR,
                    "Client provided insufficient funds for deposit opening. " +
                    "Paid: " + paidMoney + ", Required: " + minimalSumToReplenish);
        }

        log.info("Transferred money sum is sufficient. Bank worker put related money to the safe.");
        log.info("The MoneyCountVerificationDelegate has finished successfully");
    }

    /**
     * Checks if the transferred money is sufficient to meet the minimum deposit requirement.
     *
     * From the transcript:
     * "We have situation when transferred money sum is more than minimal sum to replenish it."
     *
     * @param paidMoney the amount of money paid by client
     * @param minimalSum the minimum sum required for the deposit
     * @return true if paid money >= minimal sum, false otherwise
     */
    private boolean isTransferredMoneySufficient(BigDecimal paidMoney, BigDecimal minimalSum) {
        // compareTo returns: negative if less, zero if equal, positive if greater
        return paidMoney.compareTo(minimalSum) >= 0;
    }
}
