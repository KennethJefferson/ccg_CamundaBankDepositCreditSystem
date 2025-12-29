package com.example.bankservice.service.depositdelegate.client;

import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Delegate to verify client obtained SMS code from execution.
 * This delegate checks if the SMS code sent by the bank is present in the execution variables.
 * If the SMS code is not present, it throws a BPMN error to indicate that the client
 * has not obtained the verification SMS.
 *
 * From the transcript:
 * "In case the SMS is not obtained we just have to throw an exception."
 * "In case we don't have the variable sendMobileCode in execution we are going to throw exception."
 * "It means that client has not obtained the SMS code."
 */
@Component("smsObtainingByClientDelegate")
@Slf4j
public class SmsObtainingByClientDelegate implements JavaDelegate {

    /**
     * Error name for when SMS is not obtained by client.
     * Matches the error boundary event in the BPMN process.
     * From transcript: "verification SMS not obtained" / "verificationSmsNotObtained"
     */
    private static final String VERIFICATION_SMS_NOT_OBTAINED = "verificationSmsNotObtained";

    /**
     * Variable name for the mobile code sent to client.
     * From transcript: "sendMobileCode"
     */
    private static final String SEND_MOBILE_CODE = "sendMobileCode";

    /**
     * Executes the SMS obtaining verification logic.
     * Checks if the sendMobileCode variable is present in the execution.
     * If not present, throws a BPMN error to trigger the error boundary event.
     *
     * From the transcript:
     * "We are going to obtain the map of all execution variables."
     * "In case variables not contain key sendMobileCode... we have to throw an exception."
     *
     * @param execution the delegate execution context
     * @throws Exception if any error occurs during execution
     */
    @Override
    public void execute(DelegateExecution execution) throws Exception {
        log.info("The SmsObtainingByClientDelegate has started");

        // Obtain all variables from execution
        // From transcript: "execution get variables. We are going to obtain the map of all execution variables."
        Map<String, Object> variables = execution.getVariables();

        // Check if the sendMobileCode variable is present
        // From transcript: "In case variables not contain key sendMobileCode... we have to throw an exception."
        if (!variables.containsKey(SEND_MOBILE_CODE)) {
            log.warn("The verification SMS is not obtained by client. Variable '{}' not found in execution.",
                    SEND_MOBILE_CODE);

            // Throw BPMN error to be caught by error boundary event
            // From transcript: "throw new BPM error with name verification not obtained"
            // "The verification SMS is not obtained by client"
            throw new BpmnError(
                    VERIFICATION_SMS_NOT_OBTAINED,
                    "The verification SMS is not obtained by client"
            );
        }

        // SMS code is present - client has obtained it
        Object mobileCode = variables.get(SEND_MOBILE_CODE);
        log.info("Client has successfully obtained the SMS verification code: {}", mobileCode);

        log.info("The SmsObtainingByClientDelegate has finished successfully");
    }
}
