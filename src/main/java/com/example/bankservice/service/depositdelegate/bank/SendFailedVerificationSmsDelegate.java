package com.example.bankservice.service.depositdelegate.bank;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

/**
 * Delegate to send failed verification message to parent process.
 * This delegate is called when SMS verification fails after the maximum
 * number of attempts. It sends a message back to the deposit opening process
 * to indicate that SMS verification was unsuccessful.
 *
 * From the transcript:
 * "in case error boundary event will work we should to finish process by sending
 * message with unsuccessful result of validation"
 * "send validation failed message"
 * "The message will contain message failed SMS Verification"
 * "messageFailedSmsVerification"
 */
@Component("sendFailedVerificationSmsDelegate")
@Slf4j
@RequiredArgsConstructor
public class SendFailedVerificationSmsDelegate implements JavaDelegate {

    /**
     * Message name for failed SMS verification.
     * From transcript: "messageFailedSmsVerification"
     */
    private static final String FAIL_MESSAGE = "messageFailedSmsVerification";

    private final RuntimeService runtimeService;

    /**
     * Executes the message sending logic for failed verification.
     * Sends a message to the parent deposit opening process to indicate
     * that SMS verification has failed.
     *
     * From the transcript:
     * "So, first of all we should add some fail message name."
     * "And I am going to rename the message to fail message."
     * "The message will contain message failed SMS Verification."
     * "By runtime create a message correlation. Create a message with name
     * message failed SMS verification. And add the business key."
     *
     * @param execution the delegate execution context
     * @throws Exception if any error occurs during execution
     */
    @Override
    public void execute(DelegateExecution execution) throws Exception {
        log.info("The SendFailedVerificationSmsDelegate has started");

        // Obtain business key for message correlation
        // From transcript: "we just obtained the business key from execution"
        String businessKey = execution.getBusinessKey();
        log.info("Sending failed verification message with business key: {}", businessKey);

        // Send message to parent process indicating failure
        // From transcript: "by runtime create a message correlation...
        // and add the business key"
        runtimeService.createMessageCorrelation(FAIL_MESSAGE)
                .processInstanceBusinessKey(businessKey)
                .correlateWithResult();

        log.info("Failed verification message '{}' sent successfully", FAIL_MESSAGE);
        log.info("The SendFailedVerificationSmsDelegate has finished");
    }
}
