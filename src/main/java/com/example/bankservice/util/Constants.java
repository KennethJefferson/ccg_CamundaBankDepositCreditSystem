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
 * Constants class containing test clients, deposits, error names, and process keys.
 * Used throughout the application for consistent naming and test data.
 */
public final class Constants {

    private Constants() {
        // Utility class - prevent instantiation
    }

    // ==================== PROCESS KEYS ====================

    /**
     * Main deposit credit process key - the orchestration process
     */
    public static final String MAIN_DEPOSIT_CREDIT_PROCESS = "main-deposit-credit-process";

    /**
     * Deposit opening process key
     */
    public static final String DEPOSIT_OPENING_PROCESS = "deposit-opening";

    /**
     * Credit obtaining process key
     */
    public static final String CREDIT_OBTAINING_PROCESS = "credit-obtaining";

    /**
     * Going home process key
     */
    public static final String GOING_HOME_PROCESS = "going-home";

    /**
     * SMS verification subprocess key
     */
    public static final String SMS_VERIFICATION_PROCESS = "sms-verification";

    // ==================== ERROR NAMES ====================

    /**
     * Error thrown when an operation is suddenly interrupted (e.g., missing passport)
     */
    public static final String SUDDEN_OPERATION_INTERRUPTION_ERROR = "sudden-operation-interruption-error";

    /**
     * Error thrown when SMS validation fails after max retries
     */
    public static final String SMS_VALIDATION_ERROR = "sms-validation-error";

    /**
     * Error thrown when client validation fails (police wanted, blacklist, etc.)
     */
    public static final String CLIENT_VALIDATION_ERROR = "client-validation-error";

    /**
     * Error thrown when deposit selection limit exceeded
     */
    public static final String DEPOSIT_CHOOSING_LIMIT_ERROR = "deposit-choosing-limit-error";

    /**
     * Error thrown when client has insufficient funds
     */
    public static final String INSUFFICIENT_FUNDS_ERROR = "insufficient-funds-error";

    // ==================== BPMN ERROR NAMES ====================

    /**
     * Error name when verification SMS is not obtained by client
     * From transcript: "verification SMS not obtained"
     */
    public static final String VERIFICATION_SMS_NOT_OBTAINED = "verificationSmsNotObtained";

    /**
     * Error name when SMS verification attempts limit is exceeded
     * From transcript: "limit of verification SMS attempts exceeded"
     */
    public static final String LIMIT_OF_VERIFICATION_SMS_ATTEMPTS_EXCEEDED = "limitOfVerificationSmsAttemptsExceeded";

    // ==================== VARIABLE NAMES ====================

    public static final String VAR_CLIENT = "client";
    public static final String VAR_TAXI_COST = "taxiCost";
    public static final String VAR_TRANSPORT_MODE = "transportMode";
    public static final String VAR_TICKET = "ticket";
    public static final String VAR_DEPOSIT_LIST = "depositList";
    public static final String VAR_SELECTED_DEPOSIT = "selectedDeposit";
    public static final String VAR_DEPOSIT_NAME = "depositName";
    public static final String VAR_BANK_DEPOSITS = "bankDeposits";
    public static final String VAR_SMS_CODE = "smsCode";
    public static final String VAR_SMS_SEND_COUNT = "smsSendCount";
    public static final String VAR_IS_EXISTING_CLIENT = "isExistingClient";
    public static final String VAR_IS_EXISTING_USER = "isExistingUser";
    public static final String VAR_IS_VALID_USER = "isValidUser";
    public static final String VAR_DEPOSIT_CONTRACT = "depositContract";
    public static final String VAR_DEPOSIT_CHOOSING_COUNT = "depositChoosingCount";

    // SMS Verification Variable Names (from transcript)
    public static final String VAR_SEND_MOBILE_CODE = "sendMobileCode";
    public static final String VAR_OBTAINED_MOBILE_CODE = "obtainedMobileCode";
    public static final String VAR_SEND_MOBILE_CODE_COUNT = "sendMobileCodeCount";
    public static final String VAR_IS_SMS_CODE_VALID = "isSmsCodeValid";

    // ==================== MESSAGE NAMES ====================

    /**
     * Message to start SMS verification process
     * From transcript: "messageStartSmsVerification"
     */
    public static final String MSG_START_SMS_VERIFICATION = "messageStartSmsVerification";

    /**
     * Message for successful SMS verification
     * From transcript: "messageSuccessSmsVerification"
     */
    public static final String MSG_SMS_VERIFICATION_SUCCESS = "messageSuccessSmsVerification";

    /**
     * Message for failed SMS verification
     * From transcript: "messageFailedSmsVerification"
     */
    public static final String MSG_SMS_VERIFICATION_FAILED = "messageFailedSmsVerification";

    // ==================== TEST WALLETS ====================

    /**
     * Wallet for Dmitri test client - 100.12 initial balance
     */
    private static final Wallet DMITRI_WALLET = Wallet.builder()
            .moneyCount(new BigDecimal("100.12"))
            .build();

    /**
     * Wallet for Tick test client - 2122.02 initial balance
     */
    private static final Wallet TICK_WALLET = Wallet.builder()
            .moneyCount(new BigDecimal("2122.02"))
            .build();

    /**
     * Wallet for rich test client - 50000.00 initial balance
     */
    private static final Wallet RICH_WALLET = Wallet.builder()
            .moneyCount(new BigDecimal("50000.00"))
            .build();

    /**
     * Wallet for John test client - 2020.20 initial balance
     */
    private static final Wallet JOHN_WALLET = Wallet.builder()
            .moneyCount(new BigDecimal("2020.20"))
            .build();

    // ==================== TEST PASSPORTS ====================

    /**
     * Passport for Dmitri test client
     */
    private static final Passport DMITRI_PASSPORT = Passport.builder()
            .identicalNumber("H123H123")
            .name("Dmitri")
            .surname("Dark")
            .addressOfRegistration("Sol Street")
            .birthDate(LocalDate.parse("1988-03-20"))
            .validFrom(LocalDate.parse("2021-11-11"))
            .validTo(LocalDate.parse("2031-11-11"))
            .build();

    /**
     * Passport for Anna test client
     */
    private static final Passport ANNA_PASSPORT = Passport.builder()
            .identicalNumber("A456A456")
            .name("Anna")
            .surname("Smith")
            .addressOfRegistration("Moon Avenue")
            .birthDate(LocalDate.parse("1990-05-15"))
            .validFrom(LocalDate.parse("2020-01-01"))
            .validTo(LocalDate.parse("2030-01-01"))
            .build();

    /**
     * Passport for John - existing bank customer
     */
    private static final Passport JOHN_PASSPORT = Passport.builder()
            .identicalNumber("J555J555")
            .name("John")
            .surname("Doe")
            .addressOfRegistration("Garden Square")
            .birthDate(LocalDate.parse("1983-03-02"))
            .validFrom(LocalDate.parse("2022-01-12"))
            .validTo(LocalDate.parse("2032-01-12"))
            .build();

    /**
     * Passport for Mike - client wanted by police and in blacklist
     */
    private static final Passport MIKE_PASSPORT = Passport.builder()
            .identicalNumber("NC999999")
            .name("Mike")
            .surname("Clinton")
            .addressOfRegistration("White House")
            .birthDate(LocalDate.parse("1965-01-04"))
            .validFrom(LocalDate.parse("2020-12-05"))
            .validTo(LocalDate.parse("2030-12-05"))
            .build();

    // ==================== TEST CLIENTS ====================

    /**
     * Dmitri test client - has wallet and passport
     */
    public static final Client DMITRI = Client.builder()
            .id("1")
            .name("Dmitri")
            .surname("Dark")
            .address("Sol Street")
            .phoneNumber("+375111222333")
            .birthDate(LocalDate.parse("1988-03-20"))
            .wallet(DMITRI_WALLET)
            .passport(DMITRI_PASSPORT)
            .build();

    /**
     * Tick test client - has wallet but NO passport (for testing error handling)
     */
    public static final Client TICK = Client.builder()
            .id("2")
            .name("Tick")
            .surname("Tock")
            .address("Tick Tock Square")
            .phoneNumber("+375444555666")
            .birthDate(LocalDate.parse("1990-01-01"))
            .wallet(TICK_WALLET)
            .passport(null)  // No passport - will trigger BPMN error
            .build();

    /**
     * Anna test client - rich client with valid passport
     */
    public static final Client ANNA = Client.builder()
            .id("3")
            .name("Anna")
            .surname("Smith")
            .address("Moon Avenue")
            .phoneNumber("+375777888999")
            .birthDate(LocalDate.parse("1990-05-15"))
            .wallet(RICH_WALLET)
            .passport(ANNA_PASSPORT)
            .build();

    /**
     * Client wanted by police (for testing validation)
     */
    public static final Client WANTED_CLIENT = Client.builder()
            .id("4")
            .name("Wanted")
            .surname("Criminal")
            .address("Unknown")
            .phoneNumber("+375000000000")
            .birthDate(LocalDate.parse("1985-01-01"))
            .wallet(Wallet.builder().moneyCount(new BigDecimal("1000.00")).build())
            .passport(Passport.builder()
                    .identicalNumber("W000W000")
                    .name("Wanted")
                    .surname("Criminal")
                    .addressOfRegistration("Unknown")
                    .birthDate(LocalDate.parse("1985-01-01"))
                    .validFrom(LocalDate.parse("2020-01-01"))
                    .validTo(LocalDate.parse("2030-01-01"))
                    .build())
            .build();

    /**
     * Client on blacklist (for testing validation)
     */
    public static final Client BLACKLISTED_CLIENT = Client.builder()
            .id("5")
            .name("Blacklisted")
            .surname("Person")
            .address("Blocked Street")
            .phoneNumber("+375111111111")
            .birthDate(LocalDate.parse("1980-06-15"))
            .wallet(Wallet.builder().moneyCount(new BigDecimal("5000.00")).build())
            .passport(Passport.builder()
                    .identicalNumber("B111B111")
                    .name("Blacklisted")
                    .surname("Person")
                    .addressOfRegistration("Blocked Street")
                    .birthDate(LocalDate.parse("1980-06-15"))
                    .validFrom(LocalDate.parse("2019-01-01"))
                    .validTo(LocalDate.parse("2029-01-01"))
                    .build())
            .build();

    /**
     * John - existing bank customer with wallet
     */
    public static final Client JOHN = Client.builder()
            .id("6")
            .name("John")
            .surname("Doe")
            .address("Garden Square")
            .phoneNumber("+375999666999")
            .birthDate(LocalDate.parse("1983-03-02"))
            .wallet(JOHN_WALLET)
            .passport(JOHN_PASSPORT)
            .build();

    /**
     * Mike - client wanted by police and in blacklist
     */
    public static final Client MIKE = Client.builder()
            .id("7")
            .name("Mike")
            .surname("Clinton")
            .address("White House")
            .phoneNumber("+375222555222")
            .birthDate(LocalDate.parse("1965-01-04"))
            .wallet(null)  // Mike has no wallet
            .passport(MIKE_PASSPORT)
            .build();

    // ==================== TEST DEPOSITS ====================

    /**
     * Early Spring deposit - 10% rate, 3 months (from transcript)
     */
    public static final Deposit EARLY_SPRING = Deposit.builder()
            .id("DEP_SPRING")
            .name("Early Spring")
            .currency("USD")
            .rate(new BigDecimal("10.00"))
            .termMonths(3)
            .minAmount(new BigDecimal("10.00"))
            .maxAmount(new BigDecimal("50000.00"))
            .description("Early Spring deposit with 10% annual rate")
            .build();

    /**
     * Hot Summer deposit - 15% rate, 6 months (from transcript)
     */
    public static final Deposit HOT_SUMMER = Deposit.builder()
            .id("DEP_SUMMER")
            .name("Hot Summer")
            .currency("USD")
            .rate(new BigDecimal("15.00"))
            .termMonths(6)
            .minAmount(new BigDecimal("100.00"))
            .maxAmount(new BigDecimal("75000.00"))
            .description("Hot Summer deposit with 15% annual rate")
            .build();

    /**
     * Colorful Autumn deposit - 12% rate, 9 months (from transcript)
     */
    public static final Deposit COLORFUL_AUTUMN = Deposit.builder()
            .id("DEP_AUTUMN")
            .name("Colorful Autumn")
            .currency("USD")
            .rate(new BigDecimal("12.00"))
            .termMonths(9)
            .minAmount(new BigDecimal("15.00"))
            .maxAmount(new BigDecimal("60000.00"))
            .description("Colorful Autumn deposit with 12% annual rate")
            .build();

    /**
     * Standard savings deposit - 5% rate, 12 months
     */
    public static final Deposit STANDARD_DEPOSIT = Deposit.builder()
            .id("DEP001")
            .name("Standard Savings")
            .currency("USD")
            .rate(new BigDecimal("5.00"))
            .termMonths(12)
            .minAmount(new BigDecimal("100.00"))
            .maxAmount(new BigDecimal("50000.00"))
            .description("Standard savings deposit with competitive interest rate")
            .build();

    /**
     * Premium deposit - 7% rate, 24 months
     */
    public static final Deposit PREMIUM_DEPOSIT = Deposit.builder()
            .id("DEP002")
            .name("Premium Deposit")
            .currency("USD")
            .rate(new BigDecimal("7.00"))
            .termMonths(24)
            .minAmount(new BigDecimal("5000.00"))
            .maxAmount(new BigDecimal("100000.00"))
            .description("Premium deposit with higher returns for larger investments")
            .build();

    /**
     * Short term deposit - 3% rate, 3 months
     */
    public static final Deposit SHORT_TERM_DEPOSIT = Deposit.builder()
            .id("DEP003")
            .name("Short Term Savings")
            .currency("USD")
            .rate(new BigDecimal("3.00"))
            .termMonths(3)
            .minAmount(new BigDecimal("50.00"))
            .maxAmount(new BigDecimal("10000.00"))
            .description("Short term deposit for flexible savings")
            .build();

    /**
     * Euro deposit - 4% rate, 12 months
     */
    public static final Deposit EURO_DEPOSIT = Deposit.builder()
            .id("DEP004")
            .name("Euro Savings")
            .currency("EUR")
            .rate(new BigDecimal("4.00"))
            .termMonths(12)
            .minAmount(new BigDecimal("100.00"))
            .maxAmount(new BigDecimal("50000.00"))
            .description("Euro-denominated savings deposit")
            .build();

    /**
     * List of bank deposits (from transcript - seasonal deposits)
     */
    public static final List<Deposit> BANK_DEPOSITS = Arrays.asList(
            EARLY_SPRING,
            HOT_SUMMER,
            COLORFUL_AUTUMN
    );

    /**
     * List of all available deposits
     */
    public static final List<Deposit> ALL_DEPOSITS = Arrays.asList(
            STANDARD_DEPOSIT,
            PREMIUM_DEPOSIT,
            SHORT_TERM_DEPOSIT,
            EURO_DEPOSIT
    );

    // ==================== VALIDATION LISTS ====================

    /**
     * List of passport numbers that are wanted by police
     */
    public static final List<String> POLICE_WANTED_LIST = Arrays.asList(
            "W000W000",  // Wanted Criminal
            "CRIMINAL1",
            "CRIMINAL2"
    );

    /**
     * List of passport numbers that are blacklisted by the bank
     */
    public static final List<String> BLACKLIST = Arrays.asList(
            "B111B111",  // Blacklisted Person
            "BANNED1",
            "BANNED2"
    );

    /**
     * List of clients that are wanted by police (for validation service)
     */
    public static final List<Client> POLICE_WANTED_CLIENTS = Arrays.asList(
            WANTED_CLIENT,
            MIKE  // Mike is also wanted by police
    );

    /**
     * List of clients that are in bank blacklist (for validation service)
     */
    public static final List<Client> BANK_BLACKLIST_CLIENTS = Arrays.asList(
            BLACKLISTED_CLIENT,
            MIKE  // Mike is also in blacklist
    );

    /**
     * List of passports for existing bank clients (for ClientExistingCheckingDelegate)
     */
    public static final List<Passport> BANK_EXISTING_CLIENTS_PASSPORTS = Arrays.asList(
            DMITRI_PASSPORT,  // Dmitri is an existing client
            JOHN_PASSPORT     // John is an existing client
    );

    // ==================== SMS CONFIGURATION ====================

    /**
     * Maximum number of SMS send attempts
     */
    public static final int MAX_SMS_SEND_COUNT = 3;

    /**
     * Maximum number of deposit choosing attempts
     */
    public static final int MAX_DEPOSIT_CHOOSING_COUNT = 3;
}
