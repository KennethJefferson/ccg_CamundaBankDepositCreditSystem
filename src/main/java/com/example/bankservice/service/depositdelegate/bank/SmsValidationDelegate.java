package com.example.bankservice.service.depositdelegate.bank;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Delegate to validate SMS code matches, handles retry limit.
 * This delegate compares the SMS code sent to the client with the code
 * entered by the client in the user task form. It also tracks the number
 * of failed validation attempts and throws an error when the limit is exceeded.
 *
 * From the transcript:
 * "First of all I suggested that it will be nice to obtain a few variables from execution.
 * The first one variable is obtained mobile code. It is variable from our user task.
 * So it's this code the user have put into form.
 * And the second one variable is send mobile code. The send mobile code it's variable
 * that bank worker has sent to user."
 *
 * Comment points from the process:
 * 1. Check if obtained SMS code is not null
 * 2. Check if they are equal
 * 3. If not equal increase code error count
 * 4. In case error count is more than appropriate throw exception
 */
@Component("smsValidationDelegate")
@Slf4j
public class SmsValidationDelegate implements JavaDelegate {

    /**
     * Variable name for the code obtained/entered by client from form.
     * From transcript: "obtainedMobileCode"
     */
    private static final String OBTAINED_MOBILE_CODE = "obtainedMobileCode";

    /**
     * Variable name for the mobile code sent to client.
     * From transcript: "sendMobileCode"
     */
    private static final String SEND_MOBILE_CODE = "sendMobileCode";

    /**
     * Variable name for tracking send mobile code count.
     * From transcript: "sendMobileCodeCount"
     */
    private static final String SEND_MOBILE_CODE_COUNT = "sendMobileCodeCount";

    /**
     * Variable name for the validation result (used in gateway).
     * From transcript: "isSmsCodeValid"
     */
    private static final String IS_SMS_CODE_VALID = "isSmsCodeValid";

    /**
     * Error name when SMS validation attempts limit is exceeded.
     * From transcript: "limit of verification SMS attempts exceeded"
     */
    private static final String LIMIT_OF_VERIFICATION_SMS_ATTEMPTS_EXCEEDED = "limitOfVerificationSmsAttemptsExceeded";

    /**
     * Maximum number of validation attempts allowed (3 attempts).
     * From transcript: "if set mobile code count is equal to 3 for example a third attempt"
     */
    private static final int MAX_ATTEMPTS = 3;

    /**
     * Executes the SMS validation logic.
     * Compares the sent SMS code with the client-entered code,
     * tracks validation errors, and sets the result for the gateway.
     *
     * From transcript:
     * "After that we have checked if them are not null and if them are equal.
     * And in case them are not equal we should to draw exception and increase count of sending code."
     *
     * @param execution the delegate execution context
     * @throws Exception if any error occurs during execution
     */
    @Override
    public void execute(DelegateExecution execution) throws Exception {
        log.info("The SmsValidationDelegate has started");

        // Obtain variables from execution
        // From transcript: "execution get variable with name obtained mobile code"
        Integer obtainedMobileCode = (Integer) execution.getVariable(OBTAINED_MOBILE_CODE);

        // From transcript: "The next one variable might be the send mobile code"
        Integer sendMobileCode = (Integer) execution.getVariable(SEND_MOBILE_CODE);

        log.info("Comparing codes - Obtained: {}, Sent: {}", obtainedMobileCode, sendMobileCode);

        // Check if any of them is null
        // From transcript: "In case any of them is null we should to draw some exception"
        // "We are going to use simple ifn expression with object from Apache common length 3 any null"
        if (ObjectUtils.anyNull(obtainedMobileCode, sendMobileCode)) {
            log.error("One of the arguments is null. obtainedMobileCode={}, sendMobileCode={}",
                    obtainedMobileCode, sendMobileCode);
            throw new IllegalArgumentException(
                    String.format("One of the arguments is null. obtainedMobileCode=%s, sendMobileCode=%s",
                            obtainedMobileCode, sendMobileCode));
        }

        // Check if they are equal
        // From transcript: "in case them are equal we have to add to execution set variable
        // with name is sms code valid with value true"
        if (obtainedMobileCode.equals(sendMobileCode)) {
            log.info("SMS code validation successful! Codes match.");
            execution.setVariable(IS_SMS_CODE_VALID, true);
        } else {
            // Not equal - handle failure
            // From transcript: "else if not we have to add the logic increasing count of sending mobile code"
            log.warn("The verification SMS code does not match the sent one");

            // Get current count or default to 1
            // From transcript: "Let's try to get variable sent mobile code count from execution...
            // And let's add the optional of nullable since this variable might be null...Or else it might be the one."
            Integer sendMobileCodeCount = Optional.ofNullable(
                    (Integer) execution.getVariable(SEND_MOBILE_CODE_COUNT))
                    .orElse(1);

            execution.setVariable(SEND_MOBILE_CODE_COUNT, sendMobileCodeCount);

            log.info("Current sendMobileCodeCount: {}", sendMobileCodeCount);

            // Check if limit exceeded
            // From transcript: "if set mobile code count is equal to 3 for example a third attempt
            // to send mobile code we should draw exception"
            if (sendMobileCodeCount.equals(MAX_ATTEMPTS)) {
                log.error("Maximum validation attempts ({}) reached. Throwing BPMN error.", MAX_ATTEMPTS);
                throw new BpmnError(
                        LIMIT_OF_VERIFICATION_SMS_ATTEMPTS_EXCEEDED,
                        "The count of chances to verify mobile code is greater than allowed"
                );
            }

            // Set validation result to false for gateway
            // From transcript: "we proceed our logic with execution set variable is sms code valid false"
            execution.setVariable(IS_SMS_CODE_VALID, false);
        }

        log.info("The SmsValidationDelegate has finished");
    }
}
