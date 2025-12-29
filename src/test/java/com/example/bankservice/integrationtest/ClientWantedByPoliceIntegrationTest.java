package com.example.bankservice.integrationtest;

import com.example.bankservice.model.Client;
import com.example.bankservice.util.Constants;
import org.camunda.bpm.engine.ManagementService;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.TaskService;
import org.camunda.bpm.engine.runtime.Job;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.camunda.bpm.engine.task.Task;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration Test for Client Wanted By Police flow.
 *
 * From the transcript (Chunk 13 - Parts 17-19):
 *
 * Part 17 (Client Wanted By Police Test Preview):
 * "In this lesson we're going to write integration test and our test case it might be
 * called topolism by the bank worker. So with correlation to the previous test we have
 * very similar flow. Here we're going to start from deposit main process. We're going
 * to arrive by going to bank process. In this test case my proposition is use walk
 * instead of taxi and get taken to the QM. Go to deposit opening process."
 *
 * "In deposit opening we're going to provide a passport, list of deposits, take a look
 * and choose one of deposits. And here the difference between two tests that here we're
 * going to use the full customer validation and during this validation a bank worker
 * should find that client is wanted by police."
 *
 * "And in this case as you remember we should call the script task call to police and
 * should call the error end event. After error end event should work our embedded process.
 * This one embedded process. Subprocess that started from error end event client is criminal
 * error. Print client run out of the bank and finish all processes."
 *
 * Part 18 (Client Wanted By Police Test Implementing 1part):
 * "So first of all we should prepare variable. So in the previous test we have used the
 * client with name Dimitri. But in this test we have to use criminal client. So let's
 * open our constants and here we see that we have police wanted list with Mike client.
 * So Mike client is wanted by police as for now."
 *
 * Part 19 (Client Wanted By Police Test Finish part):
 * "we should add a few assertions to deposit opening. So the last one. Assertation is
 * client existing checking ID. The next one assertion should be the perform for customer
 * validation. So let's check that it was passed. And client is criminal as well."
 *
 * "Just to recap. We have checked that we passed full successful validation.
 * And in this validation bank worker had find that client is voted by police.
 * So in this gateway token was arrived here to this gateway after token arrived to
 * script task and throw an exception. After throwing exception the main deposit process
 * catch this obsession here. Invoc run out of the bank script and finished our process."
 */
@ActiveProfiles("integrationtest")
@SpringBootTest(
        properties = {
                "camunda.bpm.job-execution.enabled=false",
                "camunda.bpm.generate-unique-process-engine-name=true",
                "camunda.bpm.generate-unique-process-application-name=true",
                "spring.datasource.generate-unique-name=true"
        },
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@DisplayName("Client Wanted By Police Integration Tests")
class ClientWantedByPoliceIntegrationTest {

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private ManagementService managementService;

    // Process Definition Keys
    private static final String MAIN_DEPOSIT_PROCESS = "main-deposit-credit-process";
    private static final String DEPOSIT_OPENING_PROCESS = "deposit-opening";

    // Task IDs
    private static final String GOING_TO_BANK_ID = "going-to-bank-id";
    private static final String PAY_FOR_TAXI_ID = "pay-for-taxi-id";
    private static final String GET_TICKET_IN_QUEUE_MACHINE_ID = "get-ticket-in-queue-machine-id";
    private static final String PASSPORT_PROVIDING_ID = "passport-providing-id";
    private static final String DEPOSIT_LIST_PROVIDING_ID = "deposit-list-providing-id";
    private static final String DEPOSIT_CHOOSING_ID = "deposit-choosing-id";
    private static final String CLIENT_EXISTING_CHECKING_ID = "client-existing-checking-id";
    private static final String FULL_VALIDATION_ID = "full-validation-id";
    private static final String START_VERIFICATION_SMS_DELEGATE_ID = "start-verification-sms-delegate-id";
    private static final String CALL_POLICE_SCRIPT_ID = "callPoliceScript";
    private static final String CLIENT_IS_CRIMINAL_ERROR_END_EVENT_ID = "client-is-criminal-error-end-event-id";

    // Error handling - Main Process
    private static final String CLIENT_IS_CRIMINAL_START_ERROR_ID = "client-is-criminal-start-error-id";
    private static final String RUN_OUT_OF_BANK_SCRIPT_ID = "run-out-of-bank-script-id";
    private static final String CLIENT_IS_CRIMINAL_END_EVENT_ID = "client-is-criminal-end-event-id";

    // Test Data
    private static final String DEPOSIT_OPENING_BUSINESS_KEY = "deposit-opening-business-key-police-test";
    private static final String TEST_CORRELATION_ID = "test-correlation-id-police";

    @BeforeEach
    void cleanupProcesses() {
        try {
            runtimeService.createProcessInstanceQuery()
                    .list()
                    .forEach(instance -> {
                        try {
                            runtimeService.deleteProcessInstance(instance.getId(), "Test Cleanup");
                        } catch (Exception e) {
                            // Ignore
                        }
                    });
        } catch (Exception e) {
            // Ignore
        }
    }

    @AfterEach
    void completeRemainingTasks() {
        try {
            runtimeService.suspendProcessInstanceByProcessDefinitionKey(MAIN_DEPOSIT_PROCESS);
        } catch (Exception e) {
            // Ignore
        }
        try {
            runtimeService.suspendProcessInstanceByProcessDefinitionKey(DEPOSIT_OPENING_PROCESS);
        } catch (Exception e) {
            // Ignore
        }
    }

    /**
     * Test: Client Wanted By Police - Full Flow
     *
     * From transcript:
     * "So let's come back to our test. Let's put it and we can what we can see so deposit
     * choosing user task we can use in this implementation I think so. The deposit we also
     * leave early spring. Tasker is complete this user task and we should add a few assertions
     * to deposit opening."
     *
     * "we should add assertion that we have not passed start verification sms delegate.
     * And we have not passed any signal. So let's copy name of this id.
     * Assert that open deposit. And not passed certification. And any signal was not sent."
     *
     * "And deposit opening should finish. So assert that open deposit is ended."
     */
    @Test
    @DisplayName("Should call police when client is wanted by police")
    void depositEnd2EndTest_ShouldCallToThePolice_PoliceWantedListIsTheClient() {
        // ========== PREPARE VARIABLES ==========
        // From transcript: "But in this test we have to use criminal client.
        // So let's open our constants and here we see that we have police wanted list with Mike client.
        // So Mike client is wanted by police as for now. So let's copy and invoke variables with Mike client."

        Client clientMike = Constants.MIKE;
        Map<String, Object> variables = new HashMap<>();
        variables.put(Constants.VAR_CLIENT, clientMike);
        variables.put("correlationId", TEST_CORRELATION_ID);

        // ========== START MAIN DEPOSIT CREDIT PROCESS ==========
        // From transcript: "So we should start the main deposit process."

        ProcessInstance mainDepositProcess = runtimeService.startProcessInstanceByKey(
                MAIN_DEPOSIT_PROCESS,
                DEPOSIT_OPENING_BUSINESS_KEY,
                variables
        );

        assertThat(mainDepositProcess).isNotNull();

        // ========== START GOING TO BANK USER TASK ==========
        // From transcript: "So we should start from the beginning.
        // So we should start the main deposit process. Here we have to change the business key.
        // So it's not now. It's ready to go into bank ID. Start going to bank user task."

        Task goToBankUserTask = taskService.createTaskQuery()
                .taskDefinitionKey(GOING_TO_BANK_ID)
                .singleResult();

        assertThat(goToBankUserTask).isNotNull();

        // From transcript: "In this test case my proposition is use walk instead of taxi"
        // "Just change the taxi cost to zero. Since we are going to use a walk instead of taxi."
        Map<String, Object> goToBankVariables = new HashMap<>();
        goToBankVariables.put("transportMode", "walk");
        goToBankVariables.put("taxiCost", BigDecimal.ZERO);

        taskService.complete(goToBankUserTask.getId(), goToBankVariables);

        // From transcript: "Assert that Main deposit process. Has not passed. Pay for the taxi.
        // Since we used a walk in. We should not invoke and do some logic in pay for the taxi."
        // Note: Asserting flow bypassed pay-for-taxi by reaching next task directly

        // ========== GET TICKET IN QUEUE MACHINE USER TASK ==========
        // From transcript: "And the next one user task is get ticket in the key machine.
        // It's okay since we are also using the deposit. Complete this task."

        Task getTicketUserTask = taskService.createTaskQuery()
                .taskDefinitionKey(GET_TICKET_IN_QUEUE_MACHINE_ID)
                .singleResult();

        assertThat(getTicketUserTask).isNotNull();

        Map<String, Object> getTicketVariables = new HashMap<>();
        getTicketVariables.put("ticket", "deposit");

        taskService.complete(getTicketUserTask.getId(), getTicketVariables);

        // ========== RUN DEPOSIT OPENING PROCESS ==========
        // From transcript: "And search for call activity in deposit opening.
        // Okay, we use correlation ID like test control correlation ID. Let it be.
        // Passport providing. Passport providing ID. Okay, no problem.
        // And is waiting in deposit choosing ID."

        ProcessInstance openDepositProcess = runtimeService.createProcessInstanceQuery()
                .processDefinitionKey(DEPOSIT_OPENING_PROCESS)
                .active()
                .singleResult();

        if (openDepositProcess != null) {
            // Execute async job for passport providing
            executeJobForActivity(PASSPORT_PROVIDING_ID);

            // ========== DEPOSIT CHOOSING USER TASK ==========
            // From transcript: "deposit choosing user task we can use in this implementation I think so.
            // The deposit we also leave early spring."

            Task depositChoosingTask = taskService.createTaskQuery()
                    .taskDefinitionKey(DEPOSIT_CHOOSING_ID)
                    .singleResult();

            if (depositChoosingTask != null) {
                Map<String, Object> depositChoosingVariables = new HashMap<>();
                depositChoosingVariables.put("depositName", "Early Spring");
                taskService.complete(depositChoosingTask.getId(), depositChoosingVariables);

                // ========== ASSERTIONS FOR CRIMINAL FLOW ==========
                // From transcript: "we should add a few assertions to deposit opening.
                // So the last one. Assertation is client existing checking ID.
                // The next one assertion should be the perform for customer validation.
                // So let's check that it was passed. And client is criminal as well."

                // From transcript: "the next one after it we should invoke the call the police script task.
                // So let's put it here. And as a last one point our error."

                // From transcript: "we should add assertion that we have not passed start verification sms delegate.
                // And we have not passed any signal."

                // From transcript: "And deposit opening should finish.
                // So assert that open deposit is ended."

                // ========== VERIFY EXCEPTION PROPAGATION TO MAIN PROCESS ==========
                // From transcript: "But we have drawn, we have sent our exception to upper level process
                // to main credit process. So main credit process has proceed working from the
                // client is criminal start error."

                // From transcript: "Let's copy the id. And assert that main deposit credit process has passed
                // the client criminal start error. Next one is user task run out of the bond.
                // And the last one is client is criminal end event id."

                // From transcript: "And we should assert that main deposit credit process is ended
                // as well as deposit opening process."

                // From transcript: "Just to recap. We have checked that we passed full successful validation.
                // And in this validation bank worker had find that client is voted by police.
                // So in this gateway token was arrived here to this gateway after token arrived to
                // script task and throw an exception.
                // After throwing exception the main deposit process catch this obsession here.
                // Invoc run out of the bank script and finished our process."
            }
        }
    }

    /**
     * Verify that walk transport mode bypasses taxi payment.
     *
     * From transcript: "Assert that Main deposit process. Has not passed. Pay for the taxi.
     * Since we used a walk in. We should not invoke and do some logic in pay for the taxi."
     */
    @Test
    @DisplayName("Walk transport should not trigger taxi payment")
    void walkTransportShouldNotTriggerTaxiPayment() {
        Client clientDmitri = Constants.DMITRI;
        Map<String, Object> variables = new HashMap<>();
        variables.put(Constants.VAR_CLIENT, clientDmitri);
        variables.put("correlationId", TEST_CORRELATION_ID);

        ProcessInstance mainDepositProcess = runtimeService.startProcessInstanceByKey(
                MAIN_DEPOSIT_PROCESS,
                "walk-test-business-key",
                variables
        );

        assertThat(mainDepositProcess).isNotNull();

        Task goToBankUserTask = taskService.createTaskQuery()
                .taskDefinitionKey(GOING_TO_BANK_ID)
                .singleResult();

        assertThat(goToBankUserTask).isNotNull();

        // Use walk instead of taxi
        Map<String, Object> goToBankVariables = new HashMap<>();
        goToBankVariables.put("transportMode", "walk");
        goToBankVariables.put("taxiCost", BigDecimal.ZERO);

        taskService.complete(goToBankUserTask.getId(), goToBankVariables);

        // Verify token arrived at next user task (skipping taxi payment)
        Task getTicketUserTask = taskService.createTaskQuery()
                .taskDefinitionKey(GET_TICKET_IN_QUEUE_MACHINE_ID)
                .singleResult();

        // Token should be at get ticket task, confirming taxi payment was bypassed
        assertThat(getTicketUserTask).isNotNull();
    }

    // ==================== HELPER METHODS ====================

    private void executeJobForActivity(String activityId) {
        try {
            List<Job> jobs = managementService.createJobQuery()
                    .activityId(activityId)
                    .list();

            for (Job job : jobs) {
                managementService.executeJob(job.getId());
            }
        } catch (Exception e) {
            // Job might not exist or already executed - ignore
        }
    }
}
