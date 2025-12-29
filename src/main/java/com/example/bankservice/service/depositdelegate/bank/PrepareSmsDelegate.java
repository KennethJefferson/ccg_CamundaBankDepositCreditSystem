package com.example.bankservice.service.depositdelegate.bank;

import com.example.bankservice.model.Client;
import com.example.bankservice.util.Constants;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Random;

/**
 * Delegate to generate random SMS code and track send count.
 * This delegate prepares a random verification code, sends it to the client
 * (by setting it in execution variables), and increments the send count
 * to track how many times SMS has been sent.
 *
 * From the transcript:
 * "we're going to create a random SMS code send this code to the client"
 * "we have to do some count" - tracking send attempts
 * "after third attempt of the creating SMS we are going to throw an exception"
 */
@Component("prepareSmsDelegate")
@Slf4j
public class PrepareSmsDelegate implements JavaDelegate {

    /**
     * Variable name for the mobile code sent to client.
     */
    private static final String SEND_MOBILE_CODE = "sendMobileCode";

    /**
     * Variable name for tracking how many times SMS has been sent.
     */
    private static final String SEND_MOBILE_CODE_COUNT = "sendMobileCodeCount";

    /**
     * Maximum bound for random code generation (generates 0-999999).
     */
    private static final int CODE_BOUND = 1000000;

    /**
     * Executes the SMS preparation and sending logic.
     * Generates a random SMS code, sets it in execution variables,
     * and increments the send count.
     *
     * @param execution the delegate execution context
     * @throws Exception if any error occurs during execution
     */
    @Override
    public void execute(DelegateExecution execution) throws Exception {
        log.info("The PrepareSmsDelegate has started");

        // Obtain the client variable from execution
        Client client = (Client) execution.getVariable(Constants.VAR_CLIENT);
        log.info("Preparation for SMS sending to telephone number: {}", client.getPhoneNumber());

        // Generate random SMS code
        int smsCode = prepareSmsCode();
        log.info("Generated SMS code: {}", smsCode);

        // Set the SMS code to execution variable for client to obtain
        execution.setVariable(SEND_MOBILE_CODE, smsCode);
        log.info("Sending verification mobile code to client: {}", client.getName());

        // Update the send count
        // Try to get existing count from execution, increment by 1 or set to 1 if first time
        Integer currentCount = (Integer) execution.getVariable(SEND_MOBILE_CODE_COUNT);

        int newCount = Optional.ofNullable(currentCount)
                .map(count -> count + 1)
                .orElse(1);

        execution.setVariable(SEND_MOBILE_CODE_COUNT, newCount);
        log.info("SMS send count updated to: {}", newCount);

        log.info("The PrepareSmsDelegate has finished successfully");
    }

    /**
     * Generates a random SMS verification code.
     *
     * @return a random integer between 0 and 999999
     */
    private int prepareSmsCode() {
        return new Random().nextInt(CODE_BOUND);
    }
}
