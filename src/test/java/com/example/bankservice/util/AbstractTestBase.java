package com.example.bankservice.util;

import com.example.bankservice.model.Client;
import com.example.bankservice.model.Deposit;
import com.example.bankservice.model.Passport;
import com.example.bankservice.model.Wallet;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Abstract test base class providing test data for unit and integration tests.
 *
 * From the transcript:
 * "Here we have to add some test values we're going to add the test values
 * and run our new test in the next lesson"
 *
 * This class provides:
 * - Pre-configured Client objects with different wallet amounts for DMN testing
 * - Pre-configured Passport objects for validation testing
 * - Pre-configured Deposit objects for deposit processing tests
 * - Helper methods for creating test data
 */
public abstract class AbstractTestBase {

    // === Client Test Data ===

    /**
     * Client with $5 in wallet - should get "walking" transport
     * From transcript: "In case the money is less or equal to for example $10.
     * The client does not have enough money. So it might be transport might be walking."
     */
    protected static final Client CLIENT_WALKING = Client.builder()
            .id("client-001")
            .name("John")
            .surname("Walker")
            .address("123 Main Street, City")
            .phoneNumber("+1234567890")
            .birthDate(LocalDate.of(1990, 5, 15))
            .wallet(Wallet.builder().moneyCount(new BigDecimal("5.00")).build())
            .passport(createValidPassport("PASS001", "John", "Walker"))
            .build();

    /**
     * Client with $15 in wallet - should get "city bus" transport
     * From transcript: "The next one condition. It might be from $10 to $20.
     * In case client has something like $11, $12, $19. The diamond diagram returns as the city bus."
     */
    protected static final Client CLIENT_CITY_BUS = Client.builder()
            .id("client-002")
            .name("Mike")
            .surname("Busser")
            .address("456 Oak Avenue, Town")
            .phoneNumber("+1234567891")
            .birthDate(LocalDate.of(1985, 8, 22))
            .wallet(Wallet.builder().moneyCount(new BigDecimal("15.00")).build())
            .passport(createValidPassport("PASS002", "Mike", "Busser"))
            .build();

    /**
     * Client with $25 in wallet - should get "metro" transport
     * From transcript: "The next one condition. It might be between $20 and $30.
     * In this case it might be the metro."
     */
    protected static final Client CLIENT_METRO = Client.builder()
            .id("client-003")
            .name("Sarah")
            .surname("Metro")
            .address("789 Elm Street, Village")
            .phoneNumber("+1234567892")
            .birthDate(LocalDate.of(1992, 3, 10))
            .wallet(Wallet.builder().moneyCount(new BigDecimal("25.00")).build())
            .passport(createValidPassport("PASS003", "Sarah", "Metro"))
            .build();

    /**
     * Client with $35 in wallet - should get "taxi" transport
     * From transcript: "The next one might be between $30 and $40. It's a lot of money.
     * So client may be going home by taxi. Why not? He is a rich guy."
     */
    protected static final Client CLIENT_TAXI = Client.builder()
            .id("client-004")
            .name("Alex")
            .surname("Taxman")
            .address("101 Pine Road, Borough")
            .phoneNumber("+1234567893")
            .birthDate(LocalDate.of(1988, 11, 25))
            .wallet(Wallet.builder().moneyCount(new BigDecimal("35.00")).build())
            .passport(createValidPassport("PASS004", "Alex", "Taxman"))
            .build();

    /**
     * Client with $50 in wallet - should get "rent car" transport
     * From transcript: "And last one condition. In our case it may be in case the client
     * has more than $40. He have opportunity to get a rent car."
     */
    protected static final Client CLIENT_RENT_CAR = Client.builder()
            .id("client-005")
            .name("Dmitry")
            .surname("Richman")
            .address("202 Luxury Lane, Uptown")
            .phoneNumber("+1234567894")
            .birthDate(LocalDate.of(1980, 7, 4))
            .wallet(Wallet.builder().moneyCount(new BigDecimal("50.00")).build())
            .passport(createValidPassport("PASS005", "Dmitry", "Richman"))
            .build();

    /**
     * Client with $100 in wallet - for deposit replenishment testing
     * From transcript: "So my client wallet is 100 minimal sum 50 so we just get 50 dollars"
     */
    protected static final Client CLIENT_RICH = Client.builder()
            .id("client-006")
            .name("Robert")
            .surname("Wealthy")
            .address("500 Gold Street, Richville")
            .phoneNumber("+1234567895")
            .birthDate(LocalDate.of(1975, 2, 28))
            .wallet(Wallet.builder().moneyCount(new BigDecimal("100.00")).build())
            .passport(createValidPassport("PASS006", "Robert", "Wealthy"))
            .build();

    /**
     * Client with exactly $10 in wallet - boundary case for walking
     */
    protected static final Client CLIENT_BOUNDARY_10 = Client.builder()
            .id("client-007")
            .name("Ten")
            .surname("Dollar")
            .address("10 Boundary Street")
            .phoneNumber("+1234567896")
            .birthDate(LocalDate.of(1995, 1, 1))
            .wallet(Wallet.builder().moneyCount(new BigDecimal("10.00")).build())
            .passport(createValidPassport("PASS007", "Ten", "Dollar"))
            .build();

    /**
     * Client with exactly $20 in wallet - boundary case for city bus
     */
    protected static final Client CLIENT_BOUNDARY_20 = Client.builder()
            .id("client-008")
            .name("Twenty")
            .surname("Dollar")
            .address("20 Boundary Street")
            .phoneNumber("+1234567897")
            .birthDate(LocalDate.of(1995, 2, 2))
            .wallet(Wallet.builder().moneyCount(new BigDecimal("20.00")).build())
            .passport(createValidPassport("PASS008", "Twenty", "Dollar"))
            .build();

    /**
     * Client with exactly $30 in wallet - boundary case for metro
     */
    protected static final Client CLIENT_BOUNDARY_30 = Client.builder()
            .id("client-009")
            .name("Thirty")
            .surname("Dollar")
            .address("30 Boundary Street")
            .phoneNumber("+1234567898")
            .birthDate(LocalDate.of(1995, 3, 3))
            .wallet(Wallet.builder().moneyCount(new BigDecimal("30.00")).build())
            .passport(createValidPassport("PASS009", "Thirty", "Dollar"))
            .build();

    /**
     * Client with exactly $40 in wallet - boundary case for taxi
     */
    protected static final Client CLIENT_BOUNDARY_40 = Client.builder()
            .id("client-010")
            .name("Forty")
            .surname("Dollar")
            .address("40 Boundary Street")
            .phoneNumber("+1234567899")
            .birthDate(LocalDate.of(1995, 4, 4))
            .wallet(Wallet.builder().moneyCount(new BigDecimal("40.00")).build())
            .passport(createValidPassport("PASS010", "Forty", "Dollar"))
            .build();

    // === Deposit Test Data ===

    /**
     * Early Spring deposit product
     */
    protected static final Deposit DEPOSIT_EARLY_SPRING = Deposit.builder()
            .id("deposit-001")
            .name("Early Spring")
            .currency("USD")
            .rate(new BigDecimal("5.5"))
            .termMonths(12)
            .minAmount(new BigDecimal("10.00"))
            .maxAmount(new BigDecimal("10000.00"))
            .description("Spring deposit with competitive rates")
            .build();

    /**
     * Summer Breeze deposit product
     */
    protected static final Deposit DEPOSIT_SUMMER_BREEZE = Deposit.builder()
            .id("deposit-002")
            .name("Summer Breeze")
            .currency("USD")
            .rate(new BigDecimal("6.0"))
            .termMonths(6)
            .minAmount(new BigDecimal("50.00"))
            .maxAmount(new BigDecimal("50000.00"))
            .description("Short-term summer deposit")
            .build();

    /**
     * Autumn Gold deposit product
     */
    protected static final Deposit DEPOSIT_AUTUMN_GOLD = Deposit.builder()
            .id("deposit-003")
            .name("Autumn Gold")
            .currency("EUR")
            .rate(new BigDecimal("4.5"))
            .termMonths(24)
            .minAmount(new BigDecimal("100.00"))
            .maxAmount(new BigDecimal("100000.00"))
            .description("Long-term deposit in EUR")
            .build();

    /**
     * List of all available deposits
     */
    protected static final List<Deposit> ALL_DEPOSITS = Arrays.asList(
            DEPOSIT_EARLY_SPRING,
            DEPOSIT_SUMMER_BREEZE,
            DEPOSIT_AUTUMN_GOLD
    );

    // === Passport Test Data ===

    /**
     * Valid passport with future expiration
     */
    protected static final Passport VALID_PASSPORT = Passport.builder()
            .identicalNumber("VALID123")
            .name("Test")
            .surname("User")
            .addressOfRegistration("123 Test Street")
            .birthDate(LocalDate.of(1990, 1, 1))
            .validFrom(LocalDate.now().minusYears(5))
            .validTo(LocalDate.now().plusYears(5))
            .build();

    /**
     * Expired passport for validation testing
     */
    protected static final Passport EXPIRED_PASSPORT = Passport.builder()
            .identicalNumber("EXPIRED456")
            .name("Expired")
            .surname("User")
            .addressOfRegistration("456 Old Street")
            .birthDate(LocalDate.of(1985, 6, 15))
            .validFrom(LocalDate.now().minusYears(10))
            .validTo(LocalDate.now().minusYears(1))
            .build();

    // === Helper Methods ===

    /**
     * Creates a valid passport with given details
     *
     * @param identicalNumber Passport ID number
     * @param name First name
     * @param surname Last name
     * @return Passport object with valid dates
     */
    protected static Passport createValidPassport(String identicalNumber, String name, String surname) {
        return Passport.builder()
                .identicalNumber(identicalNumber)
                .name(name)
                .surname(surname)
                .addressOfRegistration("Default Address, City")
                .birthDate(LocalDate.of(1990, 1, 1))
                .validFrom(LocalDate.now().minusYears(2))
                .validTo(LocalDate.now().plusYears(8))
                .build();
    }

    /**
     * Creates a client with specified wallet amount
     *
     * @param name Client name
     * @param moneyCount Amount of money in wallet
     * @return Client object with specified wallet amount
     */
    protected static Client createClientWithMoney(String name, double moneyCount) {
        return Client.builder()
                .id("dynamic-client-" + System.currentTimeMillis())
                .name(name)
                .surname("TestSurname")
                .address("Dynamic Address")
                .phoneNumber("+1111111111")
                .birthDate(LocalDate.of(1990, 5, 15))
                .wallet(Wallet.builder().moneyCount(BigDecimal.valueOf(moneyCount)).build())
                .passport(createValidPassport("DYN" + System.currentTimeMillis(), name, "TestSurname"))
                .build();
    }

    /**
     * Creates a client with specified wallet amount as BigDecimal
     *
     * @param name Client name
     * @param moneyCount Amount of money in wallet
     * @return Client object with specified wallet amount
     */
    protected static Client createClientWithMoney(String name, BigDecimal moneyCount) {
        return Client.builder()
                .id("dynamic-client-" + System.currentTimeMillis())
                .name(name)
                .surname("TestSurname")
                .address("Dynamic Address")
                .phoneNumber("+1111111111")
                .birthDate(LocalDate.of(1990, 5, 15))
                .wallet(Wallet.builder().moneyCount(moneyCount).build())
                .passport(createValidPassport("DYN" + System.currentTimeMillis(), name, "TestSurname"))
                .build();
    }

    // === SMS Verification Test Data ===

    /**
     * Valid SMS code for testing
     */
    protected static final String VALID_SMS_CODE = "744041";

    /**
     * Invalid SMS code for testing
     */
    protected static final String INVALID_SMS_CODE = "000000";

    // === Transport Decision Test Data ===

    /**
     * Transport type for clients with <= $10
     */
    protected static final String TRANSPORT_WALKING = "walking";

    /**
     * Transport type for clients with $10-$20
     */
    protected static final String TRANSPORT_CITY_BUS = "city bus";

    /**
     * Transport type for clients with $20-$30
     */
    protected static final String TRANSPORT_METRO = "metro";

    /**
     * Transport type for clients with $30-$40
     */
    protected static final String TRANSPORT_TAXI = "taxi";

    /**
     * Transport type for clients with > $40
     */
    protected static final String TRANSPORT_RENT_CAR = "rent car";
}
