package com.example.bankservice.goinghomeprocess;

import com.example.bankservice.model.Client;
import com.example.bankservice.util.AbstractTestBase;
import org.camunda.bpm.dmn.engine.DmnDecision;
import org.camunda.bpm.dmn.engine.DmnDecisionResult;
import org.camunda.bpm.dmn.engine.DmnEngine;
import org.camunda.bpm.dmn.engine.impl.DefaultDmnEngineConfiguration;
import org.camunda.bpm.engine.variable.VariableMap;
import org.camunda.bpm.engine.variable.Variables;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.InputStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Choose Transport To Home DMN decision table.
 *
 * From the transcript:
 * "Welcome back guys today we going to write some unit test for our DMN schema
 * so let go to our test package and here under the bank service we're going to
 * create new package with name going home process okay under this package we're
 * going to create a new class it might be choose transport to home test"
 *
 * "Since we have a lot of decisions in our DMN table we have to create the
 * parameterized test"
 *
 * Tests the DMN table rules:
 * - <= $10 -> walking
 * - $10-$20 -> city bus
 * - $20-$30 -> metro
 * - $30-$40 -> taxi
 * - > $40 -> rent car
 */
@DisplayName("Tests for Going Home Process using DMN Demo")
class ChooseTransportToHomeTest extends AbstractTestBase {

    private DmnEngine dmnEngine;
    private DmnDecision dmnDecision;

    /**
     * Setup method to initialize DMN engine and load decision table.
     *
     * From the transcript:
     * "We have to create some setup before implementing the test method so we have to
     * add publicVoy setup the DMN engine it might be before each and we should to add
     * some value create the DMN engine so we type DMN engine echo new default DMN
     * engine configuration engine configuration look good build engine"
     *
     * "The next one deal is the load our DMN table our DMN file"
     */
    @BeforeEach
    void setUp() {
        // Create DMN engine
        // From transcript: "DMN engine echo new default DMN engine configuration engine configuration look good build engine"
        dmnEngine = new DefaultDmnEngineConfiguration().buildEngine();

        // Load DMN file
        // From transcript: "get a class loader get a resource stream okay and let's add
        // the package where our DMN file is located so our DMN file located is under resources DMN"
        InputStream inputStream = getClass().getClassLoader()
                .getResourceAsStream("dmn/choose-transport-to-home-dmn.dmn");

        // Assert input stream is not null
        // From transcript: "let's check that input stream is not null okay it's from JUnit 5
        // the input stream and message DMN file is not found"
        assertNotNull(inputStream, "DMN file is not found");

        // Parse decision requirement graph and get decision
        // From transcript: "with DMN engine we should to parse this input stream to obtain
        // decision graph so let's type DMN engine parse decision requirement graph and put
        // here the input stream"
        var decisionGraph = dmnEngine.parseDecisionRequirementGraph(inputStream);

        // Get decision by ID
        // From transcript: "here we have to add the name of id of our decision so let's go
        // to our commando modeler okay so here we have our decision and decision reference
        // is choose transport to home DMN"
        dmnDecision = decisionGraph.getDecision("choose-transport-to-home-dmn");

        assertNotNull(dmnDecision, "DMN decision not found");
    }

    /**
     * Parameterized test for DMN decision table.
     *
     * From the transcript:
     * "let's go to create the test method void test DMN decision so since it might be
     * parameterized test it should to obtain some variable in our case it might be
     * client and transport like a string"
     *
     * @param client The client with wallet money
     * @param expectedTransport The expected transport decision
     */
    @ParameterizedTest
    @MethodSource("clientTransportProvider")
    @DisplayName("Test DMN Decision Should Return Correct Transport In Different Input Cases")
    void testDmnDecisionShouldReturnCorrectTransportInDifferentInputCases(Client client, String expectedTransport) {
        // Create variables map with money from client wallet
        // From transcript: "we're going to create map of variables let's add variables
        // create map of variables it might be the new hash map okay and we should to add
        // to the hash map put the client the string and the client"
        VariableMap variables = Variables.createVariables()
                .putValue("money", client.getWallet().getMoneyCount().doubleValue());

        // Evaluate decision table
        // From transcript: "invoke our DMN engine to evaluate decision table so the amount
        // engine a decision table here we have to add our DMN decision and add some variables"
        DmnDecisionResult result = dmnEngine.evaluateDecision(dmnDecision, variables);

        // Assert result is not null
        // From transcript: "asserted now result okay"
        assertNotNull(result, "DMN result should not be null");

        // Assert expected transport matches result
        // From transcript: "assert equals that transport will equal to result get single result
        // let's type it transport from our parameter is equal to result get get single result
        // since the result of our DMN is single value and get entry with name transport"
        assertEquals(expectedTransport, result.getSingleResult().getEntry("transport"),
                String.format("For money %.2f, expected transport '%s'",
                        client.getWallet().getMoneyCount().doubleValue(), expectedTransport));
    }

    /**
     * Provides test data for parameterized DMN tests.
     *
     * From the transcript:
     * "this method will return us stream of client and transport okay"
     *
     * Test cases based on transcript:
     * - 0.01 -> walking (less than 10)
     * - 10.00 -> walking (exactly 10, included in walking)
     * - 10.01 -> city bus (just over 10)
     * - 20.00 -> city bus (exactly 20, included in city bus)
     * - 20.01 -> metro (just over 20)
     * - 25.00 -> metro (in range)
     * - 30.00 -> metro (exactly 30, included in metro)
     * - 35.00 -> taxi (in range)
     * - 40.00 -> taxi (exactly 40, included in taxi)
     * - 45.00 -> rent car (over 40)
     *
     * @return Stream of test arguments (client, expected transport)
     */
    static Stream<Arguments> clientTransportProvider() {
        return Stream.of(
                // Walking tests (money <= 10)
                Arguments.of(createClientWithMoney("NoMoney", 0.01), TRANSPORT_WALKING),
                Arguments.of(createClientWithMoney("LittleMoney", 5.00), TRANSPORT_WALKING),
                Arguments.of(CLIENT_BOUNDARY_10, TRANSPORT_WALKING), // Exactly $10
                Arguments.of(CLIENT_WALKING, TRANSPORT_WALKING), // $5

                // City bus tests (10 < money <= 20)
                Arguments.of(createClientWithMoney("JustOver10", 10.01), TRANSPORT_CITY_BUS),
                Arguments.of(CLIENT_CITY_BUS, TRANSPORT_CITY_BUS), // $15
                Arguments.of(createClientWithMoney("Almost20", 19.99), TRANSPORT_CITY_BUS),
                Arguments.of(CLIENT_BOUNDARY_20, TRANSPORT_CITY_BUS), // Exactly $20

                // Metro tests (20 < money <= 30)
                Arguments.of(createClientWithMoney("JustOver20", 20.01), TRANSPORT_METRO),
                Arguments.of(CLIENT_METRO, TRANSPORT_METRO), // $25
                Arguments.of(createClientWithMoney("Almost30", 29.99), TRANSPORT_METRO),
                Arguments.of(CLIENT_BOUNDARY_30, TRANSPORT_METRO), // Exactly $30

                // Taxi tests (30 < money <= 40)
                Arguments.of(createClientWithMoney("JustOver30", 30.01), TRANSPORT_TAXI),
                Arguments.of(CLIENT_TAXI, TRANSPORT_TAXI), // $35
                Arguments.of(createClientWithMoney("Almost40", 39.99), TRANSPORT_TAXI),
                Arguments.of(CLIENT_BOUNDARY_40, TRANSPORT_TAXI), // Exactly $40

                // Rent car tests (money > 40)
                Arguments.of(createClientWithMoney("JustOver40", 40.01), TRANSPORT_RENT_CAR),
                Arguments.of(createClientWithMoney("RichClient", 45.00), TRANSPORT_RENT_CAR),
                Arguments.of(CLIENT_RENT_CAR, TRANSPORT_RENT_CAR), // $50
                Arguments.of(CLIENT_RICH, TRANSPORT_RENT_CAR) // $100
        );
    }

    /**
     * Test walking boundary at exactly $10.
     *
     * From the transcript (Postman testing):
     * "Ok, what about exactly the 10, 0, 1. It's of course also walking.
     * Since we have the 10 not included to city bus. You can see it here.
     * We use the square bracket here. So the 10 value is not included here.
     * It's still included to the walking."
     */
    @ParameterizedTest
    @MethodSource("walkingBoundaryProvider")
    @DisplayName("Test Walking Boundary Cases")
    void testWalkingBoundary(double money, String expectedTransport) {
        VariableMap variables = Variables.createVariables()
                .putValue("money", money);

        DmnDecisionResult result = dmnEngine.evaluateDecision(dmnDecision, variables);

        assertNotNull(result);
        assertEquals(expectedTransport, result.getSingleResult().getEntry("transport"));
    }

    static Stream<Arguments> walkingBoundaryProvider() {
        return Stream.of(
                Arguments.of(9.99, TRANSPORT_WALKING),
                Arguments.of(10.00, TRANSPORT_WALKING),  // 10 is still walking
                Arguments.of(10.01, TRANSPORT_CITY_BUS)  // Just over 10 is city bus
        );
    }

    /**
     * Test city bus boundary cases.
     *
     * From the transcript:
     * "Ok, looks good. What about 20, 0, 1. Aha, we have next one value metro."
     */
    @ParameterizedTest
    @MethodSource("cityBusBoundaryProvider")
    @DisplayName("Test City Bus Boundary Cases")
    void testCityBusBoundary(double money, String expectedTransport) {
        VariableMap variables = Variables.createVariables()
                .putValue("money", money);

        DmnDecisionResult result = dmnEngine.evaluateDecision(dmnDecision, variables);

        assertNotNull(result);
        assertEquals(expectedTransport, result.getSingleResult().getEntry("transport"));
    }

    static Stream<Arguments> cityBusBoundaryProvider() {
        return Stream.of(
                Arguments.of(15.00, TRANSPORT_CITY_BUS),
                Arguments.of(20.00, TRANSPORT_CITY_BUS),  // 20 is still city bus
                Arguments.of(20.01, TRANSPORT_METRO)      // Just over 20 is metro
        );
    }

    /**
     * Test metro boundary cases.
     */
    @ParameterizedTest
    @MethodSource("metroBoundaryProvider")
    @DisplayName("Test Metro Boundary Cases")
    void testMetroBoundary(double money, String expectedTransport) {
        VariableMap variables = Variables.createVariables()
                .putValue("money", money);

        DmnDecisionResult result = dmnEngine.evaluateDecision(dmnDecision, variables);

        assertNotNull(result);
        assertEquals(expectedTransport, result.getSingleResult().getEntry("transport"));
    }

    static Stream<Arguments> metroBoundaryProvider() {
        return Stream.of(
                Arguments.of(25.00, TRANSPORT_METRO),
                Arguments.of(30.00, TRANSPORT_METRO),   // 30 is still metro
                Arguments.of(30.01, TRANSPORT_TAXI)     // Just over 30 is taxi
        );
    }

    /**
     * Test taxi boundary cases.
     *
     * From the transcript:
     * "Maybe we just add a 5 here. So it might be more than 40.
     * And we can see the rent car."
     */
    @ParameterizedTest
    @MethodSource("taxiBoundaryProvider")
    @DisplayName("Test Taxi Boundary Cases")
    void testTaxiBoundary(double money, String expectedTransport) {
        VariableMap variables = Variables.createVariables()
                .putValue("money", money);

        DmnDecisionResult result = dmnEngine.evaluateDecision(dmnDecision, variables);

        assertNotNull(result);
        assertEquals(expectedTransport, result.getSingleResult().getEntry("transport"));
    }

    static Stream<Arguments> taxiBoundaryProvider() {
        return Stream.of(
                Arguments.of(35.00, TRANSPORT_TAXI),
                Arguments.of(40.00, TRANSPORT_TAXI),     // 40 is still taxi
                Arguments.of(40.01, TRANSPORT_RENT_CAR), // Just over 40 is rent car
                Arguments.of(45.00, TRANSPORT_RENT_CAR)  // Clearly rent car
        );
    }

    /**
     * Test rent car for high amounts.
     *
     * From the transcript:
     * "And what about the 40. As well taxi. Maybe we just add a 5 here.
     * So it might be more than 40. And we can see the rent car."
     */
    @ParameterizedTest
    @MethodSource("rentCarProvider")
    @DisplayName("Test Rent Car Cases")
    void testRentCar(double money) {
        VariableMap variables = Variables.createVariables()
                .putValue("money", money);

        DmnDecisionResult result = dmnEngine.evaluateDecision(dmnDecision, variables);

        assertNotNull(result);
        assertEquals(TRANSPORT_RENT_CAR, result.getSingleResult().getEntry("transport"),
                "Money amount " + money + " should result in rent car");
    }

    static Stream<Arguments> rentCarProvider() {
        return Stream.of(
                Arguments.of(45.00),
                Arguments.of(50.00),
                Arguments.of(100.00),
                Arguments.of(500.00),
                Arguments.of(1000.00)
        );
    }
}
