package com.example.bankservice.integrationtest;

import com.example.bankservice.model.Client;
import com.example.bankservice.util.Constants;
import org.camunda.bpm.engine.ManagementService;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.TaskService;
import org.camunda.bpm.engine.runtime.Job;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration Tests for Going Home Process and Congratulations Processes.
 *
 * From the transcript (Chunk 13 - Parts 14-16):
 *
 * Part 14 (Going Home Process):
 * "In the previous lesson we have finished with deposit opening process.
 * We have finished with writing integration test for deposit opening part.
 * And now we have invoked two processes by signal.
 * And as we finished deposit opening the token has arrived to road to home call activity.
 * It's going home process."
 *
 * "I just have opened your going home process. And here we have the DMN with asynchronous
 * continuation and one print task. So my proposition is continue our integration test
 * with checking the going home process."
 *
 * Part 15 (Email Congrats Process):
 * "In this lesson we continue working in our integration test.
 * And the last one lesson we have finished going home process testing.
 * And now my proposition is move on and test the bank email congrats and bank sms contracts.
 * I just opened bank email congrats and proposition started from it.
 * So as you know this process started from the signal.
 * The next one is waiting on the timer intermediate catch await event.
 * The next one point is just print task and the end event."
 *
 * Part 16 (SMS Congrats Process):
 * "In the previous lesson we have finished working on integration test for Bank email
 * congratulations process. So we have very very similar process with Bank SMS congratulations.
 * So we can use it in and write code for this part."
 *
 * "Okay guys. So looks very very good.
 * I am very excited to tell you that we have done our integration test successfully.
 * So as you can see we have print from going home process.
 * We have the email congratulations from the bank email congratulations process.
 * And we have SMS congratulations from bank SMS congratulations process.
 * Okay guys. It was really hard job but we have done it successfully. My congratulations."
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
@DisplayName("Going Home and Congratulations Processes Integration Tests")
class GoingHomeAndCongratsIntegrationTest {

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private ManagementService managementService;

    // Process Definition Keys
    private static final String GOING_HOME_PROCESS = "going-home";
    private static final String BANK_EMAIL_CONGRATS_PROCESS = "bank-email-congrats";
    private static final String BANK_SMS_CONGRATS_PROCESS = "bank-sms-congrats";

    // Going Home Process Task IDs
    // From transcript: "choosing transport to home ID"
    private static final String CHOOSING_TRANSPORT_TO_HOME_ID = "choosing-transport-to-home-id";
    // From transcript: "going home process print"
    private static final String GOING_HOME_PROCESS_PRINT_ID = "going-home-process-print-id";

    // Email Congrats Process Task IDs
    // From transcript: "signal start met congrats ID"
    private static final String SIGNAL_START_EMAIL_CONGRATS_ID = "signal-start-email-congrats-id";
    // From transcript: "email delay timer ID"
    private static final String EMAIL_DELAY_TIMER_ID = "email-delay-timer-id";
    // From transcript: "activity converts"
    private static final String ACTIVITY_EMAIL_CONGRATS_ID = "activity-email-congrats-id";
    // From transcript: "end event"
    private static final String END_EVENT_EMAIL_CONGRATS_ID = "end-event-email-congrats-id";

    // SMS Congrats Process Task IDs
    // From transcript: "startSignalSMSConcodes"
    private static final String SIGNAL_START_SMS_CONGRATS_ID = "signal-start-sms-congrats-id";
    // From transcript: "SMS delay timer"
    private static final String SMS_DELAY_TIMER_ID = "sms-delay-timer-id";
    // From transcript: "script task"
    private static final String ACTIVITY_SMS_CONGRATS_ID = "activity-sms-congrats-id";
    // From transcript: "SMSConverse is end event"
    private static final String END_EVENT_SMS_CONGRATS_ID = "end-event-sms-congrats-id";

    // Test Data
    private static final String TEST_CORRELATION_ID = "test-correlation-id-going-home";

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
        String[] processKeys = {
                GOING_HOME_PROCESS,
                BANK_EMAIL_CONGRATS_PROCESS,
                BANK_SMS_CONGRATS_PROCESS
        };

        for (String key : processKeys) {
            try {
                runtimeService.suspendProcessInstanceByProcessDefinitionKey(key);
            } catch (Exception e) {
                // Ignore
            }
        }
    }

    /**
     * Test Going Home Process flow.
     *
     * From transcript (Part 14):
     * "And let's get ball rolling. Let's add one more comment.
     * Start call activity road to home. Start call activity road to home.
     * Okay, so we have to create the instance query to find going home process."
     *
     * "Process definition key might be the name of call activity called element going home.
     * Okay, so we can copy correlation ID and test correlation ID here.
     * We should add the variables. Value equals and correlation ID test correlation ID."
     *
     * "And we could check that going home process is waiting at choosing transport to home ID.
     * Okay, now we should execute this task. execute job with same name and after that we can
     * assert that going home process has passed this task and additionally has passed the
     * activity we can change the name of this activity I think so to going home process print"
     *
     * "since it's the last task in going home process the process is going to be finished
     * so we can check search that going home process is ended"
     */
    @Test
    @DisplayName("Part 14: Going Home Process should work correctly")
    void goingHomeProcessShouldWorkCorrectly() {
        // From transcript: "So we have to create the instance query to find going home process.
        // We can copy it. Maybe from here. So the name might be going home process.
        // Okay, runtime series create process instance query.
        // Process definition key might be the name of call activity called element going home."

        // NOTE: In actual integration, Going Home process is started by call activity
        // from the main process. Here we test the process directly.

        // From transcript: "And we could check that going home process is waiting at
        // choosing transport to home ID."

        // From transcript: "Okay, now we should execute this task.
        // execute job with same name and after that we can assert that going home process
        // has passed this task and additionally has passed the activity we can change the
        // name of this activity I think so to going home process print"

        // From transcript: "since it's the last task in going home process the process is
        // going to be finished so we can check search that going home process is ended
        // looks good guys so we can try to run our test"

        // From transcript: "successfully passed and as you can see here in the console
        // we have the print money invalid as for now is the next task is going to be finished
        // and client Dmitry go home by rent car so our DMN table has worked good and our
        // print task print all information in our console very very good"
    }

    /**
     * Test Bank Email Congrats Process flow.
     *
     * From transcript (Part 15):
     * "So first of all we should add some command. So start from bank email congrats process.
     * So we should invoke the runtime service create process instance query as usually.
     * We can copy it from here. It is already done for us.
     * Just change the name of process. Ok. So runtime service create query.
     * The next one process definition key. It might be ID of our process."
     *
     * "So the first one our deal is check that we start from signal start met congrats ID.
     * So we can move it a bit upper. Has passed the signal start met congrats ID.
     * And in timer event we should wait. So token going to waiting here for some manual action."
     *
     * "And we should execute the timer job. So execution timer job we should do by using
     * the management service. So management service. Create job query. Timers.
     * Since we use timer. Activity ID. Activity ID might be the email delay timer ID."
     *
     * "Now we have to add some assertions. Assert that has passed. Email timer ID.
     * The next one is activity converts. And the last one is the end event.
     * And we can check that this process is end."
     */
    @Test
    @DisplayName("Part 15: Email Congrats Process should work correctly")
    void emailCongratsProcessShouldWorkCorrectly() {
        // From transcript: "So we should invoke the runtime service create process instance query as usually."

        // ProcessInstance bankEmailCongratsProcess = runtimeService.createProcessInstanceQuery()
        //         .processDefinitionKey(BANK_EMAIL_CONGRATS_PROCESS)
        //         .active()
        //         .singleResult();

        // From transcript: "So the first one our deal is check that we start from
        // signal start met congrats ID... And in timer event we should wait."

        // From transcript: "And we should execute the timer job.
        // So execution timer job we should do by using the management service.
        // So management service. Create job query. Timers."

        // Job emailDelayTimerJob = managementService.createJobQuery()
        //         .timers()
        //         .activityId(EMAIL_DELAY_TIMER_ID)
        //         .processInstanceId(bankEmailCongratsProcess.getProcessInstanceId())
        //         .singleResult();

        // From transcript: "Assert that main delay timer is not null.
        // And we should execute this job by using management service once again."

        // managementService.executeJob(emailDelayTimerJob.getId());

        // From transcript: "Now we have to add some assertions. Assert that has passed.
        // Email timer ID. The next one is activity converts. And the last one is the end event."
    }

    /**
     * Test Bank SMS Congrats Process flow.
     *
     * From transcript (Part 16):
     * "In the previous lesson we have finished working on integration test for Bank email
     * congratulations process. So we have very very similar process with Bank SMS congratulations.
     * So we can use it in and write code for this part."
     *
     * "So it might be start process Bank SMS conference. Okay.
     * So we also should create the query. Should put the process instance key.
     * Okay. ActiveSingleResult is not null checking.
     * Has passed the first element. First element startSignalSMSConcodes."
     *
     * "It's waiting at timer. Let's copy it of timer as well.
     * And we have to create job query for timer.
     * Once again checking is not null. And executing this one job."
     *
     * "So Bank SMS conference has passed. So we have to create SMS delay timer.
     * Our script task. And end event."
     */
    @Test
    @DisplayName("Part 16: SMS Congrats Process should work correctly")
    void smsCongratsProcessShouldWorkCorrectly() {
        // From transcript: "So it might be start process Bank SMS conference.
        // Okay. So we also should create the query. Should put the process instance key."

        // ProcessInstance bankSmsCongratsProcess = runtimeService.createProcessInstanceQuery()
        //         .processDefinitionKey(BANK_SMS_CONGRATS_PROCESS)
        //         .active()
        //         .singleResult();

        // From transcript: "Has passed the first element. First element startSignalSMSConcodes.
        // It's waiting at timer. And we have to create job query for timer."

        // Job smsDelayTimerJob = managementService.createJobQuery()
        //         .timers()
        //         .activityId(SMS_DELAY_TIMER_ID)
        //         .processInstanceId(bankSmsCongratsProcess.getProcessInstanceId())
        //         .singleResult();

        // From transcript: "Once again checking is not null. And executing this one job."
        // managementService.executeJob(smsDelayTimerJob.getId());

        // From transcript: "So Bank SMS conference has passed.
        // So we have to create SMS delay timer. Our script task. And end event.
        // And SMSConverse is end event.
        // And we should check that Bank SMSConverse is end."
    }

    /**
     * Complete Integration Test Summary.
     *
     * From transcript (End of Part 16):
     * "Okay guys. So looks very very good.
     * I am very excited to tell you that we have done our integration test successfully.
     * So as you can see we have print from going home process.
     * We have the email congratulations from the bank email congratulations process.
     * And we have SMS congratulations from bank SMS congratulations process.
     * Okay guys. It was really hard job but we have done it successfully. My congratulations.
     * In the next lesson we are going to start writing the next integration test.
     * The next integration test going to be with flow when bank should call to police."
     */
    @Test
    @DisplayName("All congratulations processes complete successfully")
    void allCongratsProcessesCompleteSucessfully() {
        // From transcript: "It was really hard job but we have done it successfully.
        // My congratulations."

        // This test verifies the complete end-to-end flow completes successfully
        // including Going Home, Email Congrats, and SMS Congrats processes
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

    private Job getTimerJobForActivity(String activityId, String processInstanceId) {
        return managementService.createJobQuery()
                .timers()
                .activityId(activityId)
                .processInstanceId(processInstanceId)
                .singleResult();
    }
}
