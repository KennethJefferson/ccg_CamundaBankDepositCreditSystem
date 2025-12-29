package com.example.bankservice.smsverification;

import com.example.bankservice.service.depositdelegate.bank.SmsValidationDelegate;
import com.example.bankservice.util.AbstractTestBase;
import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.extension.mockito.DelegateExecutionFake;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/**
 * Unit tests for SMS Validation Delegate.
 *
 * From the transcript:
 * "Welcome back guys, Dmitry is here and in the previous lesson we have created a test
 * for shoot set variable execution when arguments are not equal and we should write
 * the last one test for SMS validation delegate"
 *
 * Test scenarios covered:
 * 1. When codes are equal - should set isSmsCodeValid to true
 * 2. When codes are not equal - should set isSmsCodeValid to false
 * 3. When count of sending is 3 - should throw BpmnError
 * 4. When one argument is null - should throw IllegalArgumentException
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests for SMS Validation Delegate")
class SmsValidationDelegateTest extends AbstractTestBase {

    // Variable names from the delegate
    private static final String OBTAINED_MOBILE_CODE = "obtainedMobileCode";
    private static final String SEND_MOBILE_CODE = "sendMobileCode";
    private static final String SEND_MOBILE_CODE_COUNT = "sendMobileCodeCount";
    private static final String IS_SMS_CODE_VALID = "isSmsCodeValid";

    // Error message from the delegate
    // From transcript: "count of chances to verify mobile code is greater than allowed"
    private static final String SENT_FROM_FILE_CODE_BPM_ERROR =
            "The count of chances to verify mobile code is greater than allowed";

    @InjectMocks
    private SmsValidationDelegate smsValidationDelegate;

    // Multiple executions for different test scenarios
    private DelegateExecution execution1;
    private DelegateExecution execution2;
    private DelegateExecution execution3;
    private DelegateExecution execution4;
    private DelegateExecution execution5;

    /**
     * Setup method to initialize mock executions with different test data.
     *
     * From the transcript:
     * "Let's add the few standard annotations... And copy this part with executions.
     * Since we are going to use a few executions as well."
     */
    @BeforeEach
    void setUp() {
        // Execution 1: Both codes are equal (111)
        // From transcript: "So in first case we are going to use execution number one"
        execution1 = new DelegateExecutionFake()
                .withProcessInstanceId("test-process-1")
                .withVariable(OBTAINED_MOBILE_CODE, 111)
                .withVariable(SEND_MOBILE_CODE, 111);

        // Execution 2: One code is null
        execution2 = new DelegateExecutionFake()
                .withProcessInstanceId("test-process-2")
                .withVariable(OBTAINED_MOBILE_CODE, null)
                .withVariable(SEND_MOBILE_CODE, 111);

        // Execution 3: Send mobile code is null
        execution3 = new DelegateExecutionFake()
                .withProcessInstanceId("test-process-3")
                .withVariable(OBTAINED_MOBILE_CODE, 111)
                .withVariable(SEND_MOBILE_CODE, null);

        // Execution 4: Codes are equal with count = 1
        execution4 = new DelegateExecutionFake()
                .withProcessInstanceId("test-process-4")
                .withVariable(OBTAINED_MOBILE_CODE, 222)
                .withVariable(SEND_MOBILE_CODE, 222)
                .withVariable(SEND_MOBILE_CODE_COUNT, 1);

        // Execution 5: Codes are NOT equal (for testing failure scenario)
        // From transcript: "So in this case we can use the execution number 5 since in
        // execution number 5 we have obtained mobile code 222 and set mobile code 111
        // so they are different they are not equal"
        execution5 = new DelegateExecutionFake()
                .withProcessInstanceId("test-process-5")
                .withVariable(OBTAINED_MOBILE_CODE, 222)
                .withVariable(SEND_MOBILE_CODE, 111);
    }

    /**
     * Test that validation succeeds when codes match.
     *
     * From the transcript:
     * "We should check that if codes are equal, the execution should have
     * variable isSmsCodeValid with value true"
     */
    @Test
    @DisplayName("Should set isSmsCodeValid to true when codes are equal")
    void shouldSetVariableToExecutionWhenArgumentsAreEqual() throws Exception {
        // when
        smsValidationDelegate.execute(execution1);

        // then
        assertThat(execution1.getVariable(IS_SMS_CODE_VALID))
                .as("isSmsCodeValid should be true when codes match")
                .isEqualTo(true);
    }

    /**
     * Test that validation fails when codes don't match.
     *
     * From the transcript:
     * "In this lesson we continue working on the SMS validation delegate test and
     * my proposition is cover by test scenario when the obtained mobile code is
     * not equal to sent mobile code so in this case we should see in execution
     * variable with name is SMS code valid with value false"
     */
    @Test
    @DisplayName("Should set isSmsCodeValid to false when codes are not equal")
    void shouldSetVariableToExecutionWhenArgumentsAreNotEqual() throws Exception {
        // given - set sendMobileCodeCount to 1 (not at limit yet)
        // From transcript: "before it we should to add to execution number 5 variable
        // sent mobile code 1 this one variable with value 1"
        execution5.setVariable(SEND_MOBILE_CODE_COUNT, 1);

        // when
        smsValidationDelegate.execute(execution5);

        // then
        assertThat(execution5.getVariable(IS_SMS_CODE_VALID))
                .as("isSmsCodeValid should be false when codes don't match")
                .isEqualTo(false);

        // From transcript: "and assert that execution number 5 get variable SMS mobile
        // code count with value 1"
        assertThat(execution5.getVariable(SEND_MOBILE_CODE_COUNT))
                .as("sendMobileCodeCount should be 1")
                .isEqualTo(1);
    }

    /**
     * Test that BpmnError is thrown when max attempts reached.
     *
     * From the transcript:
     * "We should write the last one test for SMS validation delegate and my
     * proposition is cover the scenario when the sentMobile code is equal to 3
     * so this part of code will be in invoke shoot true BPM an error"
     *
     * "if set mobile code count is equal to 3 for example a third attempt to
     * send mobile code we should draw exception"
     */
    @Test
    @DisplayName("Should throw BpmnError when count of sending is 3")
    void shouldThrowBpmnErrorWhenCountOfSendingIs3() {
        // given - set count to 3 (at limit)
        // From transcript: "to execution we should set variable setMobileCodeCount with 3 value"
        execution5.setVariable(SEND_MOBILE_CODE_COUNT, 3);

        // then - should throw BpmnError
        // From transcript: "is instance of BPM an error okay and the message should be equal
        // to the count of change to the changes to the verifiable code is greater than allowed"
        assertThatThrownBy(() -> smsValidationDelegate.execute(execution5))
                .isInstanceOf(BpmnError.class)
                .hasMessageContaining("greater than allowed");

        // From transcript: "so guys we have to check that execution has no variable
        // is SMS code valid so we should set that execution 5 has variable with name
        // SMS code valid is false"
        // Note: When exception is thrown, the isSmsCodeValid should NOT be set
        assertThat(execution5.getVariable(IS_SMS_CODE_VALID))
                .as("isSmsCodeValid should not be set when exception is thrown (or remain as previous state)")
                .isNull();
    }

    /**
     * Test that IllegalArgumentException is thrown when obtainedMobileCode is null.
     *
     * From the transcript discussion about null handling:
     * "In case any of them is null we should to draw some exception"
     */
    @Test
    @DisplayName("Should throw IllegalArgumentException when obtainedMobileCode is null")
    void shouldThrowExceptionWhenObtainedCodeIsNull() {
        // then
        assertThatThrownBy(() -> smsValidationDelegate.execute(execution2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("One of the arguments is null");
    }

    /**
     * Test that IllegalArgumentException is thrown when sendMobileCode is null.
     */
    @Test
    @DisplayName("Should throw IllegalArgumentException when sendMobileCode is null")
    void shouldThrowExceptionWhenSendCodeIsNull() {
        // then
        assertThatThrownBy(() -> smsValidationDelegate.execute(execution3))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("One of the arguments is null");
    }

    /**
     * Test that delegate executes successfully when codes match and count exists.
     */
    @Test
    @DisplayName("Should execute successfully when codes match with existing count")
    void shouldExecuteSuccessfullyWhenCodesMatchWithCount() {
        // then - should not throw any exception
        assertDoesNotThrow(() -> smsValidationDelegate.execute(execution4));

        // Verify validation result
        assertThat(execution4.getVariable(IS_SMS_CODE_VALID))
                .as("isSmsCodeValid should be true")
                .isEqualTo(true);
    }

    /**
     * Test first failed attempt (count not yet set).
     */
    @Test
    @DisplayName("Should set count to 1 on first failed attempt")
    void shouldSetCountToOneOnFirstFailedAttempt() throws Exception {
        // given - execution without count variable set
        DelegateExecution firstAttemptExecution = new DelegateExecutionFake()
                .withProcessInstanceId("test-first-attempt")
                .withVariable(OBTAINED_MOBILE_CODE, 999)
                .withVariable(SEND_MOBILE_CODE, 111);
        // No SEND_MOBILE_CODE_COUNT set - simulates first attempt

        // when
        smsValidationDelegate.execute(firstAttemptExecution);

        // then
        assertThat(firstAttemptExecution.getVariable(IS_SMS_CODE_VALID))
                .as("isSmsCodeValid should be false on first failed attempt")
                .isEqualTo(false);

        assertThat(firstAttemptExecution.getVariable(SEND_MOBILE_CODE_COUNT))
                .as("sendMobileCodeCount should be set to 1")
                .isEqualTo(1);
    }

    /**
     * Test second failed attempt.
     */
    @Test
    @DisplayName("Should increment count on second failed attempt")
    void shouldHandleSecondFailedAttempt() throws Exception {
        // given - execution with count = 2
        DelegateExecution secondAttemptExecution = new DelegateExecutionFake()
                .withProcessInstanceId("test-second-attempt")
                .withVariable(OBTAINED_MOBILE_CODE, 999)
                .withVariable(SEND_MOBILE_CODE, 111)
                .withVariable(SEND_MOBILE_CODE_COUNT, 2);

        // when
        smsValidationDelegate.execute(secondAttemptExecution);

        // then - should not throw (not at limit yet)
        assertThat(secondAttemptExecution.getVariable(IS_SMS_CODE_VALID))
                .as("isSmsCodeValid should be false")
                .isEqualTo(false);

        assertThat(secondAttemptExecution.getVariable(SEND_MOBILE_CODE_COUNT))
                .as("sendMobileCodeCount should remain 2")
                .isEqualTo(2);
    }
}
