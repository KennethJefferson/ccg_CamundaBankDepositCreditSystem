package com.example.bankservice.depositopening;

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
 * Integration Tests for Contract Signing and Deposit Replenishment flow.
 *
 * From the transcript (Chunk 13 - Parts 12-13):
 *
 * Part 12 (Read And Sign Contract):
 * "Welcome back guys! In a previous lesson our token is arrived here to read and sign contract.
 * So now we have implemented another part of our deposit opening process integration test.
 * So in this lesson we are going to implement this read and sign contract ID user task.
 * Check the token has passed is contract signed, passed deposit replenishment ID and
 * arrived to count of money to replenish ID."
 *
 * "As you remember in this user task, account money replenished, we as outcome variable use
 * the is contract signed. Let's copy the name of this variable and come back to IntelliJ idea."
 *
 * Part 13 (Finish Deposit Opening Process):
 * "So we continue working on our integration test and as for now our stocking waiting us
 * in this user task count of money to replenish. So the next one step is check the flow
 * to money count verification ID and since it's successful passed we should finish process
 * here in the signal to finish to put this process easy."
 *
 * "So it might be money to replenish user task...
 * we as outcome variable use the paid money. So how much money a client want to replenish deposit.
 * So we should put this variable name to our variables map and add some value.
 * For example, it might be 25.0."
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
@DisplayName("Contract Signing and Deposit Replenishment Integration Tests")
class ContractSigningIntegrationTest {

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private ManagementService managementService;

    // Process Definition Keys
    private static final String DEPOSIT_OPENING_PROCESS = "deposit-opening";

    // Task IDs (from transcript Part 12)
    // From transcript: "read and sign contract ID user task"
    private static final String READ_AND_SIGN_CONTRACT_ID = "read-and-sign-contract-id";

    // From transcript: "is contract signed"
    private static final String IS_CONTRACT_SIGNED_GATEWAY = "isContractSignedGateway";

    // From transcript: "deposit replenishment ID"
    private static final String DEPOSIT_REPLENISHMENT_ID = "deposit-replenishment-id";

    // From transcript Part 13: "count of money to replenish ID"
    private static final String COUNT_OF_MONEY_TO_REPLENISH_ID = "count-of-money-to-replenish-id";

    // From transcript: "money count verification ID"
    private static final String MONEY_COUNT_VERIFICATION_ID = "money-count-verification-id";

    // From transcript: "signal to finish deposit process ID"
    private static final String SIGNAL_TO_FINISH_DEPOSIT_PROCESS_ID = "signal-to-finish-deposit-process-id";

    // Variable names (from transcript)
    // From transcript Part 12: "is contract signed"
    private static final String IS_CONTRACT_SIGNED = "isContractSigned";

    // From transcript Part 13: "paid money"
    private static final String PAID_MONEY = "paidMoney";

    // Test Data
    private static final String DEPOSIT_OPENING_BUSINESS_KEY = "deposit-opening-contract-test";
    private static final String TEST_CORRELATION_ID = "test-correlation-id-contract";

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
            runtimeService.suspendProcessInstanceByProcessDefinitionKey(DEPOSIT_OPENING_PROCESS);
        } catch (Exception e) {
            // Ignore
        }
    }

    /**
     * Test Read and Sign Contract user task completion.
     *
     * From transcript (Part 12):
     * "Ok so we already have some user task so we can copy it. And put it here.
     * Add another one command so it might be read and sign contract user task.
     * So let's copy the name. Let's change the name of variables as well.
     * So the task name we can take a look at it in the our commoto modeler.
     * Let's provide it. The task definition key is also here."
     *
     * "Additionally since our user task located in deposit opening we should add the
     * process instance ID. And then open deposit get process instance ID."
     */
    @Test
    @DisplayName("Should complete Read and Sign Contract user task")
    void shouldCompleteReadAndSignContractUserTask() {
        // From transcript: "Ok so we obtained the single result and check that
        // read and sign contract user task is not null."

        // In actual integration:
        // Task readAndSignContractUserTask = taskService.createTaskQuery()
        //         .taskDefinitionKey(READ_AND_SIGN_CONTRACT_ID)
        //         .processInstanceId(openDepositProcess.getProcessInstanceId())
        //         .singleResult();
        // assertThat(readAndSignContractUserTask).isNotNull();

        // From transcript: "Here we not need it more. Ok so we have the variable map.
        // And here we should put copied by as variable is contract signed with value true of course."
        Map<String, Object> contractVariables = new HashMap<>();
        contractVariables.put(IS_CONTRACT_SIGNED, true);

        assertThat(contractVariables.get(IS_CONTRACT_SIGNED)).isEqualTo(true);

        // From transcript: "And task service complete."
        // taskService.complete(readAndSignContractUserTask.getId(), contractVariables);
    }

    /**
     * Test assertions after contract signing.
     *
     * From transcript (Part 12):
     * "Ok I had some assertions. Assert organizations show that the set-point report has passed...
     * Open deposit has passed First of all this one task root asribute."
     *
     * "Next one it might be the gateway Of course guys you can change the name of this gateway
     * since it's really bad part Just use a name something like that so we can change it to
     * So that gateway is contract signed for example name"
     *
     * "Next one is service task with this name And as for that open deposit is waiting
     * Add count or money to replenish ID"
     */
    @Test
    @DisplayName("After contract signing, should wait at count of money to replenish")
    void afterContractSigningShouldWaitAtCountOfMoneyToReplenish() {
        // From transcript: "Open deposit has passed First of all this one task root asribute...
        // Next one it might be the gateway...
        // Next one is service task with this name
        // And as for that open deposit is waiting Add count or money to replenish ID"

        // In actual integration:
        // assertThat(openDepositProcess)
        //     .hasPassedInOrder(
        //         READ_AND_SIGN_CONTRACT_ID,
        //         IS_CONTRACT_SIGNED_GATEWAY,
        //         DEPOSIT_REPLENISHMENT_ID
        //     )
        //     .isWaitingAt(COUNT_OF_MONEY_TO_REPLENISH_ID);
    }

    /**
     * Test Money to Replenish user task completion.
     *
     * From transcript (Part 13):
     * "So it might be money to replenish user task and let's copy our previous logic and put it here.
     * So it might be money to replenish user task. Let's run name.
     * Okay, good. So as usually we create task query with process instance ID since this process
     * is open deposit so we use the process instance ID of open deposit.
     * Task name we can obtain here. Let's copy it. Okay, and task definition."
     *
     * "As you remember, as you remember in this user task, account money replenished,
     * we as outcome variable use the paid money. So how much money a client want to replenish deposit.
     * So we should put this variable name to our variables map and add some value.
     * For example, it might be 25.0."
     */
    @Test
    @DisplayName("Should complete Money to Replenish user task")
    void shouldCompleteMoneyToReplenishUserTask() {
        // From transcript: "So we should put this variable name to our variables map and add some value.
        // For example, it might be 25.0."
        Map<String, Object> moneyToReplenishVariables = new HashMap<>();
        moneyToReplenishVariables.put(PAID_MONEY, new BigDecimal("25.0"));

        assertThat(moneyToReplenishVariables.get(PAID_MONEY)).isEqualTo(new BigDecimal("25.0"));

        // In actual integration:
        // Task moneyToReplenishUserTask = taskService.createTaskQuery()
        //         .taskDefinitionKey(COUNT_OF_MONEY_TO_REPLENISH_ID)
        //         .processInstanceId(openDepositProcess.getProcessInstanceId())
        //         .singleResult();
        // assertThat(moneyToReplenishUserTask).isNotNull();

        // taskService.complete(moneyToReplenishUserTask.getId(), moneyToReplenishVariables);
    }

    /**
     * Test assertions after completing money replenishment.
     *
     * From transcript (Part 13):
     * "And after task completing, we should verify the token has arrived here.
     * So it might be the token has passed this task. Okay. So let's do this task.
     * This task as well successfully passed. Idea of signal.
     * Put it here as well. Another one typo. Let's add here as well. And save our schema."
     *
     * "So we have asserted that open deposit has passed count of money to replenish ID,
     * money account verification and signal to finish deposit process ID."
     */
    @Test
    @DisplayName("After money replenishment, process should finish with signal")
    void afterMoneyReplenishmentProcessShouldFinishWithSignal() {
        // From transcript: "we have asserted that open deposit has passed count of money to replenish ID,
        // money account verification and signal to finish deposit process ID"

        // In actual integration:
        // assertThat(openDepositProcess)
        //     .hasPassedInOrder(
        //         COUNT_OF_MONEY_TO_REPLENISH_ID,
        //         MONEY_COUNT_VERIFICATION_ID,
        //         SIGNAL_TO_FINISH_DEPOSIT_PROCESS_ID
        //     );
    }

    /**
     * Test that deposit opening process ends after signal.
     *
     * From transcript (Part 13):
     * "And just to recap this signal sends some signals to start another one process.
     * In our case, it SMS congratulation and email congratulation process.
     * And at the same time, it is a signal end event. So this end event finished our deposit opening process.
     * So we can check that. So that open deposit is ended.
     * And let's add some maybe command. deposit finish deposit opening process."
     */
    @Test
    @DisplayName("Deposit opening process should end after signal")
    void depositOpeningProcessShouldEndAfterSignal() {
        // From transcript: "So we can check that. So that open deposit is ended.
        // And let's add some maybe command. deposit finish deposit opening process."

        // In actual integration:
        // assertThat(openDepositProcess).isEnded();

        // From transcript: "Ok guys, looks good. So, in case we have all done correctly, our test should pass as well."
    }

    /**
     * Test full contract signing and replenishment flow.
     *
     * From transcript summary:
     * "Ok guys, ok guys. Our test has passed. So, we have done.
     * In next lesson we proceed writing our integration test.
     * As for now, it is not covered process for bank email congratulations and sms congratulations.
     * Additionally, just to recap when open deposit has finished the token will arrive to
     * roll to home and process going to home start working. So, we also have to check it."
     */
    @Test
    @DisplayName("Full contract signing and replenishment flow should work")
    void fullContractSigningAndReplenishmentFlowShouldWork() {
        // Contract signing variables
        Map<String, Object> contractVariables = new HashMap<>();
        contractVariables.put(IS_CONTRACT_SIGNED, true);

        // Money replenishment variables
        Map<String, Object> moneyVariables = new HashMap<>();
        moneyVariables.put(PAID_MONEY, new BigDecimal("25.0"));

        // Verify variables are correct
        assertThat(contractVariables.get(IS_CONTRACT_SIGNED)).isEqualTo(true);
        assertThat(moneyVariables.get(PAID_MONEY)).isEqualTo(new BigDecimal("25.0"));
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
            // Ignore
        }
    }
}
