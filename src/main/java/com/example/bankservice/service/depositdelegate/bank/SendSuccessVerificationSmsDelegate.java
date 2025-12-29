package com.example.bankservice.service.depositdelegate.bank;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

/**
 * Delegate to send success verification message to parent process.
 * This delegate is called when SMS verification is successful.
 * It sends a message back to the deposit opening process to indicate
 * that SMS verification was completed successfully.
 *
 * From the transcript:
 * "in case the code is valid we will send validation success message
 * and continue our deposit opening process"
 * "exactly here in this ReceiveTask we are going to obtain the message,
 * receive the message with name MessageSuccessSMSVerification"
 * "So exactly this message we have to send"
 */
@Component("sendSuccessVerificationSmsDelegate")
@Slf4j
@RequiredArgsConstructor
public class SendSuccessVerificationSmsDelegate implements JavaDelegate {

    /**
     * Message name for successful SMS verification.
     * From transcript: "messageSuccessSmsVerification"
     */
    private static final String SUCCESS_MESSAGE = "messageSuccessSmsVerification";

    private final RuntimeService runtimeService;

    /**
     * Executes the message sending logic for successful verification.
     * Sends a message to the parent deposit opening process to indicate
     * that SMS verification has been completed successfully.
     *
     * From transcript:
     * "We have the RuntimeService. By using this RuntimeService we call method
     * createMessageCorrelation for message with name MessageSuccessSMSVerification.
     * We add the BusinessKey obtained from execution and invoke the method
     * correlate with result."
     *
     * @param execution the delegate execution context
     * @throws Exception if any error occurs during execution
     */
    @Override
    public void execute(DelegateExecution execution) throws Exception {
        log.info("The SendSuccessVerificationSmsDelegate has started");

        // Obtain business key for message correlation
        String businessKey = execution.getBusinessKey();
        log.info("Sending success verification message with business key: {}", businessKey);

        // Send message to parent process indicating success
        // This will be received by the receive task in deposit-opening.bpmn
        runtimeService.createMessageCorrelation(SUCCESS_MESSAGE)
                .processInstanceBusinessKey(businessKey)
                .correlateWithResult();

        log.info("Success verification message '{}' sent successfully", SUCCESS_MESSAGE);
        log.info("The SendSuccessVerificationSmsDelegate has finished");
    }
}
