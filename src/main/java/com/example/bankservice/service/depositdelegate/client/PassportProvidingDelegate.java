package com.example.bankservice.service.depositdelegate.client;

import com.example.bankservice.model.Client;
import com.example.bankservice.util.Constants;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

/**
 * Delegate to verify client has passport, throws BPMN error if missing.
 * This is the first step in the deposit opening process.
 * If the client doesn't have a passport, the process cannot continue.
 */
@Component("passportProvidingDelegate")
@Slf4j
public class PassportProvidingDelegate implements JavaDelegate {

    /**
     * Executes the passport verification logic.
     * Checks if the client has a passport. If not, throws a BPMN error
     * that will be caught by the error boundary event.
     *
     * @param execution the delegate execution context
     * @throws Exception if any error occurs during execution
     */
    @Override
    public void execute(DelegateExecution execution) throws Exception {
        log.info("The PassportProvidingDelegate has started");

        // Obtain client variable from execution
        Client client = (Client) execution.getVariable(Constants.VAR_CLIENT);

        // Check if client has a passport
        if (client.getPassport() == null) {
            log.warn(String.format("Client %s does not have a passport. Process will be interrupted.",
                    client.getName()));

            // Throw BPMN error to be caught by error boundary event
            // This error will trigger the error handler and end the deposit opening process
            throw new BpmnError(
                    Constants.SUDDEN_OPERATION_INTERRUPTION_ERROR,
                    "The passport should be present"
            );
        }

        // Client has passport - log success and continue
        log.info(String.format("Client %s has provided passport with number: %s",
                client.getName(),
                client.getPassport().getIdenticalNumber()));

        log.info("The PassportProvidingDelegate has finished successfully");
    }
}
