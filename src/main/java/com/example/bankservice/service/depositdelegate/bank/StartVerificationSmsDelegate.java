package com.example.bankservice.service.depositdelegate.bank;

import com.example.bankservice.model.Client;
import com.example.bankservice.util.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

/**
 * Delegate to start SMS verification subprocess via message correlation.
 * This delegate sends a message to start the SMS verification process,
 * which runs as a separate process instance that handles the actual SMS
 * code generation, sending, and validation.
 *
 * From the transcript:
 * "here we will going to send the message to start another one process SMS verification process"
 * "So first of all we have to add the business key. Business key is a required thing to send message."
 */
@Component("startVerificationSmsDelegate")
@Slf4j
@RequiredArgsConstructor
public class StartVerificationSmsDelegate implements JavaDelegate {

    /**
     * Message name to start SMS verification process.
     * This message is caught by the message start event in the SMS verification process.
     */
    private static final String START_MESSAGE = "message-start-sms-verification";

    private final RuntimeService runtimeService;

    /**
     * Executes the message correlation to start the SMS verification subprocess.
     * Obtains the business key from the current execution and sends a message
     * with the client data to start the SMS verification process.
     *
     * @param execution the delegate execution context
     * @throws Exception if any error occurs during execution
     */
    @Override
    public void execute(DelegateExecution execution) throws Exception {
        log.info("The StartVerificationSmsDelegate has started");

        // Obtain business key - required for message correlation
        String businessKey = execution.getBusinessKey();
        log.info("Business key obtained: {}", businessKey);

        // Obtain the client variable from execution
        Client client = (Client) execution.getVariable(Constants.VAR_CLIENT);
        log.info("Starting SMS verification for client: {}", client.getName());

        // Send message to start SMS verification process
        // This will correlate with the message start event in sms-verification.bpmn
        runtimeService.createMessageCorrelation(START_MESSAGE)
                .processInstanceBusinessKey(businessKey)
                .setVariable(Constants.VAR_CLIENT, client)
                .correlateWithResult();

        log.info("Message '{}' sent successfully to start SMS verification process", START_MESSAGE);
        log.info("The StartVerificationSmsDelegate has finished successfully");
    }
}
