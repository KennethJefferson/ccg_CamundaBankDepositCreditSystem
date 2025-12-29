package com.example.bankservice.depositopening;

import com.example.bankservice.model.Client;
import com.example.bankservice.model.DepositContract;
import com.example.bankservice.model.Wallet;
import com.example.bankservice.service.depositdelegate.bank.DepositReplenishmentDelegate;
import com.example.bankservice.util.AbstractTestBase;
import com.example.bankservice.util.Constants;
import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.extension.mockito.DelegateExecutionFake;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

/**
 * Parameterized unit tests for Deposit Replenishment Delegate.
 *
 * From the transcript:
 * "Welcome back guys, Dmitry here. Today my proposition is create unit test for
 * deposit replenishment delegate. So it's very simple delegate, nothing fancy.
 * We have to cover by test only one scenario. When a client don't have enough
 * money should be thrown BPM and error."
 *
 * "But the thing is client, different client can have different count of money
 * on his wallets. And different deposits can have different minimal sum to deposit
 * opening. So we have to use here like a test factory or we just have to test
 * a few scenarios."
 *
 * Test scenarios:
 * 1. Client money 0, contract minimal sum 0 -> OK (positive)
 * 2. Client money 10, contract minimal sum 10 -> OK (positive)
 * 3. Client money 20, contract minimal sum 10 -> OK (positive, more than needed)
 * 4. Client money 20, contract minimal sum 30 -> ERROR (not enough money)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests for Deposit Replenishment Delegate")
class DepositReplenishmentDelegateTest extends AbstractTestBase {

    private static final String VAR_PREPARED_DEPOSIT_CONTRACT = "preparedDepositContract";

    @InjectMocks
    private DepositReplenishmentDelegate depositReplenishmentDelegate;

    // Test clients with different wallet amounts
    // From transcript: "we have to create the some variables for our test go to abstract
    // textbase and let's create a few variables"
    private static final Wallet WALLET_0 = Wallet.builder()
            .moneyCount(BigDecimal.ZERO)
            .build();

    private static final Wallet WALLET_10 = Wallet.builder()
            .moneyCount(new BigDecimal("10.00"))
            .build();

    private static final Wallet WALLET_20 = Wallet.builder()
            .moneyCount(new BigDecimal("20.00"))
            .build();

    // From transcript: "it might be client with money 0"
    private static final Client CLIENT_MONEY_0 = Client.builder()
            .id("test-0")
            .name("Zero")
            .surname("Money")
            .address("Test Address")
            .phoneNumber("+1111111111")
            .wallet(WALLET_0)
            .build();

    // From transcript: "And client will have as well money 10"
    private static final Client CLIENT_MONEY_10 = Client.builder()
            .id("test-10")
            .name("Ten")
            .surname("Money")
            .address("Test Address")
            .phoneNumber("+2222222222")
            .wallet(WALLET_10)
            .build();

    // From transcript: "And the client money may be greater than it's required by deposit"
    private static final Client CLIENT_MONEY_20 = Client.builder()
            .id("test-20")
            .name("Twenty")
            .surname("Money")
            .address("Test Address")
            .phoneNumber("+3333333333")
            .wallet(WALLET_20)
            .build();

    // Test contracts with different minimal sums
    // From transcript: "So we have to create only some deposit contracts. Let's copy it.
    // Change type of deposit contract... Name may be something like contract minimal sum 0"
    private static final DepositContract CONTRACT_MINIMAL_SUM_0 = DepositContract.builder()
            .contractId("contract-0")
            .amount(BigDecimal.ZERO)
            .build();

    // From transcript: "The next one may be minimal sum 10. So it might be big decimal 10"
    private static final DepositContract CONTRACT_MINIMAL_SUM_10 = DepositContract.builder()
            .contractId("contract-10")
            .amount(new BigDecimal("10.00"))
            .build();

    // From transcript: "Maybe 30. Why not. And it might be big decimal value of 30"
    private static final DepositContract CONTRACT_MINIMAL_SUM_30 = DepositContract.builder()
            .contractId("contract-30")
            .amount(new BigDecimal("30.00"))
            .build();

    // Multiple executions for different test scenarios
    private DelegateExecution execution1;
    private DelegateExecution execution2;
    private DelegateExecution execution3;
    private DelegateExecution execution4;

    /**
     * Setup executions with different test data combinations.
     *
     * From the transcript:
     * "Okay. Looks good. So let's add the few standard annotations. We already have
     * something like that. Okay. Let's copy the name. Additionally we can copy this
     * part with executions. Since we are going to use a few executions as well."
     */
    @BeforeEach
    void setUp() {
        // Execution 1: Client money 0, contract minimal sum 0 -> OK
        // From transcript: "in this test scenario the prepared deposit contract will have
        // the minimal sum 0. And client also have money 0. So client don't have, don't
        // need to have some extra money to open this deposit."
        execution1 = new DelegateExecutionFake()
                .withProcessInstanceId("test-deposit-1")
                .withVariable(Constants.VAR_CLIENT, CLIENT_MONEY_0)
                .withVariable(VAR_PREPARED_DEPOSIT_CONTRACT, CONTRACT_MINIMAL_SUM_0);

        // Execution 2: Client money 10, contract minimal sum 10 -> OK
        // From transcript: "prepared deposit contract will have the contract minimal sum 0.
        // And client will have as well money 10"
        execution2 = new DelegateExecutionFake()
                .withProcessInstanceId("test-deposit-2")
                .withVariable(Constants.VAR_CLIENT, CLIENT_MONEY_10)
                .withVariable(VAR_PREPARED_DEPOSIT_CONTRACT, CONTRACT_MINIMAL_SUM_10);

        // Execution 3: Client money 20, contract minimal sum 10 -> OK (more than needed)
        // From transcript: "here we can leave the minimal sum in contract 10. And the
        // client money may be greater than it's required by deposit"
        execution3 = new DelegateExecutionFake()
                .withProcessInstanceId("test-deposit-3")
                .withVariable(Constants.VAR_CLIENT, CLIENT_MONEY_20)
                .withVariable(VAR_PREPARED_DEPOSIT_CONTRACT, CONTRACT_MINIMAL_SUM_10);

        // Execution 4: Client money 20, contract minimal sum 30 -> ERROR
        // From transcript: "So here we have to use the contract minimal sum 30. And
        // client money 20. So the contract required more money to open than client already has."
        execution4 = new DelegateExecutionFake()
                .withProcessInstanceId("test-deposit-4")
                .withVariable(Constants.VAR_CLIENT, CLIENT_MONEY_20)
                .withVariable(VAR_PREPARED_DEPOSIT_CONTRACT, CONTRACT_MINIMAL_SUM_30);
    }

    /**
     * Dynamic test factory for testing deposit replenishment scenarios.
     *
     * From the transcript:
     * "let's go to write our test so the test of a name maybe something like execute
     * does client has enough money to deposit replenish okay it might be as well
     * test factory and let's add some display name where is signal to test name
     * maybe execute does client has enough money to replenish"
     *
     * "since we use the test factory we should return the collection of dynamic test"
     *
     * @return Collection of dynamic tests for various scenarios
     */
    @TestFactory
    @DisplayName("Execute - does client have enough money to deposit replenish")
    Collection<DynamicTest> executeDynamicTests() {
        return List.of(
                // Test 1: Client money 0, contract minimal sum 0 -> OK
                // From transcript: "first test when client has enough money so it might
                // be positive test with positive result test money okay so in first case
                // we're going to use execution number one"
                dynamicTest(
                        "Test 1: When client has enough money (0 = 0) - should not throw",
                        () -> assertDoesNotThrow(
                                () -> depositReplenishmentDelegate.execute(execution1)
                        )
                ),

                // Test 2: Client money 10, contract minimal sum 10 -> OK
                // From transcript: "The second one test may be also positive since the
                // minimum sum of contract is 10 and client has enough money to 10 dollars
                // on his wallet"
                dynamicTest(
                        "Test 2: When client has exact money (10 = 10) - should not throw",
                        () -> assertDoesNotThrow(
                                () -> depositReplenishmentDelegate.execute(execution2)
                        )
                ),

                // Test 3: Client money 20, contract minimal sum 10 -> OK
                // From transcript: "the third one test it's also positive since contract
                // required some 10 and client has more money 20 dollars"
                dynamicTest(
                        "Test 3: When client has more money (20 > 10) - should not throw",
                        () -> assertDoesNotThrow(
                                () -> depositReplenishmentDelegate.execute(execution3)
                        )
                ),

                // Test 4: Client money 20, contract minimal sum 30 -> ERROR
                // From transcript: "test case number four when client does not have
                // enough money so in this case we should use assert thrown by method
                // assert thrown by delegate execute execution number four okay is
                // instance of some class might be ppm error clause and has message
                // containing let's check client does not have enough money to deposit opening"
                dynamicTest(
                        "Test 4: When client does not have enough money (20 < 30) - should throw BpmnError",
                        () -> assertThatThrownBy(
                                () -> depositReplenishmentDelegate.execute(execution4)
                        )
                                .isInstanceOf(BpmnError.class)
                                .hasMessageContaining("Client does not have enough money to deposit opening")
                )
        );
    }

    /**
     * Additional test - exact boundary case where client has exactly enough.
     */
    @TestFactory
    @DisplayName("Boundary tests for deposit replenishment")
    Collection<DynamicTest> boundaryTests() {
        return List.of(
                // Boundary test: Client money equals minimal sum exactly
                dynamicTest(
                        "Boundary: Client money exactly equals contract minimum - should not throw",
                        () -> {
                            Client clientExact = Client.builder()
                                    .id("test-exact")
                                    .name("Exact")
                                    .surname("Amount")
                                    .address("Test Address")
                                    .phoneNumber("+4444444444")
                                    .wallet(Wallet.builder()
                                            .moneyCount(new BigDecimal("100.00"))
                                            .build())
                                    .build();

                            DepositContract contractExact = DepositContract.builder()
                                    .contractId("contract-exact")
                                    .amount(new BigDecimal("100.00"))
                                    .build();

                            DelegateExecution executionExact = new DelegateExecutionFake()
                                    .withProcessInstanceId("test-exact")
                                    .withVariable(Constants.VAR_CLIENT, clientExact)
                                    .withVariable(VAR_PREPARED_DEPOSIT_CONTRACT, contractExact);

                            assertDoesNotThrow(() -> depositReplenishmentDelegate.execute(executionExact));
                        }
                ),

                // Boundary test: Client money is 1 cent short
                dynamicTest(
                        "Boundary: Client money is 1 cent short - should throw BpmnError",
                        () -> {
                            Client clientShort = Client.builder()
                                    .id("test-short")
                                    .name("Short")
                                    .surname("OneCent")
                                    .address("Test Address")
                                    .phoneNumber("+5555555555")
                                    .wallet(Wallet.builder()
                                            .moneyCount(new BigDecimal("99.99"))
                                            .build())
                                    .build();

                            DepositContract contractShort = DepositContract.builder()
                                    .contractId("contract-short")
                                    .amount(new BigDecimal("100.00"))
                                    .build();

                            DelegateExecution executionShort = new DelegateExecutionFake()
                                    .withProcessInstanceId("test-short")
                                    .withVariable(Constants.VAR_CLIENT, clientShort)
                                    .withVariable(VAR_PREPARED_DEPOSIT_CONTRACT, contractShort);

                            assertThatThrownBy(() -> depositReplenishmentDelegate.execute(executionShort))
                                    .isInstanceOf(BpmnError.class)
                                    .hasMessageContaining("Client does not have enough money");
                        }
                ),

                // Boundary test: Client has 1 cent more than needed
                dynamicTest(
                        "Boundary: Client has 1 cent more than needed - should not throw",
                        () -> {
                            Client clientMore = Client.builder()
                                    .id("test-more")
                                    .name("More")
                                    .surname("OneCent")
                                    .address("Test Address")
                                    .phoneNumber("+6666666666")
                                    .wallet(Wallet.builder()
                                            .moneyCount(new BigDecimal("100.01"))
                                            .build())
                                    .build();

                            DepositContract contractMore = DepositContract.builder()
                                    .contractId("contract-more")
                                    .amount(new BigDecimal("100.00"))
                                    .build();

                            DelegateExecution executionMore = new DelegateExecutionFake()
                                    .withProcessInstanceId("test-more")
                                    .withVariable(Constants.VAR_CLIENT, clientMore)
                                    .withVariable(VAR_PREPARED_DEPOSIT_CONTRACT, contractMore);

                            assertDoesNotThrow(() -> depositReplenishmentDelegate.execute(executionMore));
                        }
                )
        );
    }
}
