# CLAUDE.md - AI Assistant Context for Camunda Bank Deposit Credit System

## Project Overview

This is a **Camunda BPM 7.22** application built with **Spring Boot 3.3.x** that simulates a bank deposit and credit process. The project demonstrates advanced BPMN 2.0 workflow orchestration patterns including:

- Multi-pool process collaboration
- Error boundary events and exception handling
- Message correlation between processes
- DMN decision tables for business rules
- Signal events for parallel process triggering
- JavaScript script tasks for logging
- Embedded subprocesses for error handling

## Technology Stack

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 17 | Programming language |
| Spring Boot | 3.3.3 | Application framework |
| Camunda BPM | 7.22.0 | Workflow engine |
| H2 Database | Runtime | Embedded process database |
| Lombok | 1.18.30 | Boilerplate reduction |
| Nashorn | 15.4 | JavaScript engine for scripts |
| JUnit 5 | Latest | Unit testing |
| AssertJ | Latest | Fluent assertions |

## Project Structure

```
src/
├── main/
│   ├── java/com/example/bankservice/
│   │   ├── BankServiceApplication.java       # Main application entry
│   │   ├── controller/
│   │   │   └── BankController.java           # REST API controller
│   │   ├── model/
│   │   │   ├── Client.java                   # Client domain model
│   │   │   ├── Deposit.java                  # Deposit product model
│   │   │   ├── DepositContract.java          # Contract model
│   │   │   ├── Passport.java                 # Passport verification model
│   │   │   └── Wallet.java                   # Financial model
│   │   ├── service/
│   │   │   ├── ValidationService.java        # Validation interface
│   │   │   ├── ValidationServiceImpl.java    # Validation implementation
│   │   │   ├── depositdelegate/
│   │   │   │   ├── bank/                     # Bank-side delegates
│   │   │   │   │   ├── ClientExistingCheckingDelegate.java
│   │   │   │   │   ├── ClientFullValidationDelegate.java
│   │   │   │   │   ├── ClientParticularValidationDelegate.java
│   │   │   │   │   ├── DepositChoosingCountDelegate.java
│   │   │   │   │   ├── DepositListProvidingDelegate.java
│   │   │   │   │   ├── DepositReplenishmentDelegate.java
│   │   │   │   │   ├── DocumentPreparationDelegate.java
│   │   │   │   │   ├── MoneyCountVerificationDelegate.java
│   │   │   │   │   ├── PrepareSmsDelegate.java
│   │   │   │   │   ├── SendFailedVerificationSmsDelegate.java
│   │   │   │   │   ├── SendSuccessVerificationSmsDelegate.java
│   │   │   │   │   ├── SmsValidationDelegate.java
│   │   │   │   │   └── StartVerificationSmsDelegate.java
│   │   │   │   └── client/                   # Client-side delegates
│   │   │   │       ├── PassportProvidingDelegate.java
│   │   │   │       └── SmsObtainingByClientDelegate.java
│   │   │   └── waydelegate/
│   │   │       └── TaxiPaymentDelegate.java
│   │   └── util/
│   │       └── Constants.java                # Constants and test data
│   └── resources/
│       ├── application.yaml                  # App configuration
│       ├── bpmn/                            # BPMN process definitions
│       │   ├── main/
│       │   │   └── main-deposit-credit-process.bpmn
│       │   ├── deposit/
│       │   │   └── deposit-opening.bpmn
│       │   ├── smsverification/
│       │   │   └── sms-verification.bpmn
│       │   ├── goinghome/
│       │   │   └── going-home-process.bpmn
│       │   └── congratulations/
│       │       ├── bank-email-congrats.bpmn
│       │       └── bank-sms-congrats.bpmn
│       ├── dmn/
│       │   └── choose-transport-to-home-dmn.dmn
│       ├── script/                          # JavaScript scripts
│       │   ├── deposit/
│       │   │   ├── call-police-script.js
│       │   │   └── run-out-of-bank-script.js
│       │   ├── congratulations/
│       │   │   ├── bank-email-congrats.js
│       │   │   └── bank-sms-congrats.js
│       │   └── goinghome/
│       │       └── going-home-script.js
│       └── static/form/                     # Camunda forms
│           ├── q-machine.form
│           ├── way-to-get-to-the-bank.form
│           ├── select-bank-deposit.form
│           ├── provide-sms-validation-code.form
│           ├── contract-signing.form
│           └── deposit-replenishment.form
└── test/
    ├── java/com/example/bankservice/
    │   ├── BankServiceApplicationTests.java
    │   ├── util/
    │   │   └── AbstractTestBase.java
    │   ├── depositopening/
    │   │   ├── ContractSigningIntegrationTest.java
    │   │   └── DepositReplenishmentDelegateTest.java
    │   ├── goinghomeprocess/
    │   │   └── ChooseTransportToHomeTest.java
    │   ├── smsverification/
    │   │   ├── SmsValidationDelegateTest.java
    │   │   └── SmsVerificationIntegrationTest.java
    │   └── integrationtest/
    │       ├── ClientWantedByPoliceIntegrationTest.java
    │       ├── ContractDeclinedIntegrationTest.java
    │       ├── DepositEndToEndFullIntegrationTest.java
    │       ├── DepositEndToEndIntegrationTest.java
    │       ├── DepositOpeningProcessIntegrationTest.java
    │       ├── GoingHomeAndCongratsIntegrationTest.java
    │       ├── NotEnoughMoneyIntegrationTest.java
    │       └── SmsVerificationFailureIntegrationTest.java
    └── resources/
        ├── application.yaml
        └── application-integrationtest.yaml
```

## Key BPMN Processes

### 1. Main Deposit Credit Process (`main-deposit-credit-process`)
- **Entry Point**: Client arrives at bank
- **User Tasks**: Choose transport, get ticket
- **Call Activities**: Deposit Opening, Going Home
- **Error Handling**: Subprocesses for criminal client, insufficient funds, operation interruption

### 2. Deposit Opening Process (`deposit-opening`)
- **Client Actions**: Provide passport, choose deposit, provide SMS code, sign contract
- **Bank Actions**: Validate client, prepare documents, verify money
- **Call Activity**: SMS Verification subprocess
- **Signals**: Triggers congratulation processes

### 3. SMS Verification Process (`sms-verification`)
- **Message Start**: Triggered by message correlation
- **Retry Logic**: 3 attempts with count tracking
- **Error Boundary**: Exceeded attempts triggers error

### 4. Going Home Process (`going-home`)
- **DMN Integration**: Transport selection based on wallet amount
- **Script Task**: Console output for transport choice

### 5. Congratulations Processes
- **Email Congrats**: Timer-delayed email notification
- **SMS Congrats**: Timer-delayed SMS notification
- **Signal Start**: Both triggered by deposit completion signal

## BPMN Error Codes

| Error Code | Description | Handling |
|------------|-------------|----------|
| `clientIsCriminal` | Client on police wanted list | Run out of bank subprocess |
| `notEnoughMoney` | Insufficient wallet balance | Road to home subprocess |
| `noMoreDepositToOpen` | 3 contract declines | Road to home subprocess |
| `limitOfVerificationSmsAttemptsExceeded` | 3 invalid SMS codes | Send failed message |
| `suddenOperationInterruption` | General operation failure | Road to home subprocess |

## DMN Decision Table

**choose-transport-to-home-dmn.dmn**

| Money Amount | Transport |
|--------------|-----------|
| <= $10 | walking |
| $10 - $20 | city bus |
| $20 - $30 | metro |
| $30 - $40 | taxi |
| > $40 | rent car |

## Test Clients (Constants.java)

| Client | Wallet | Special Conditions |
|--------|--------|-------------------|
| DMITRI | $100.12 | Normal client |
| TICK | $2122.02 | No passport (triggers error) |
| ANNA | $50000.00 | Rich client |
| JOHN | $20.20 | Low balance (triggers not enough money) |
| MIKE | null | Criminal, on wanted list |
| WANTED_CLIENT | $1000.00 | On police wanted list |
| BLACKLISTED_CLIENT | $5000.00 | On bank blacklist |

## Available Deposits

| Name | Rate | Term | Min Amount |
|------|------|------|------------|
| Early Spring | 10% | 3 months | $10 |
| Hot Summer | 15% | 6 months | $100 |
| Colorful Autumn | 12% | 9 months | $15 |

## Running the Application

```bash
# Build
mvn clean package

# Run
mvn spring-boot:run

# Run tests
mvn test

# Run all tests with verification
mvn verify
```

## Camunda Web Applications

After starting, access:
- **Cockpit**: http://localhost:8080/camunda/app/cockpit
- **Tasklist**: http://localhost:8080/camunda/app/tasklist
- **Admin**: http://localhost:8080/camunda/app/admin

Default credentials: `demo` / `demo`

## Key Implementation Patterns

### JavaDelegate Pattern
```java
@Component
public class MyDelegate implements JavaDelegate {
    @Override
    public void execute(DelegateExecution execution) throws Exception {
        // Get variables
        Client client = (Client) execution.getVariable("client");
        // Business logic
        // Set variables
        execution.setVariable("result", result);
    }
}
```

### Message Correlation
```java
runtimeService.createMessageCorrelation("messageName")
    .processInstanceBusinessKey(businessKey)
    .setVariables(variables)
    .correlate();
```

### Error Throwing
```java
throw new BpmnError("errorCode", "Error message");
```

## Test Scenarios Covered

1. **Happy Path**: Complete deposit opening flow
2. **Client on Police Wanted List**: Criminal validation triggers error
3. **Contract Declined 3 Times**: Loop back and eventual error
4. **Not Enough Money**: Insufficient funds for deposit
5. **SMS Verification Failure**: 3 invalid SMS codes
6. **Going Home with DMN**: Transport selection based on wallet
7. **Congratulations Processes**: Signal-triggered notifications

## Important Notes

- **Asynchronous Continuation**: Used on service tasks to enable job execution in tests
- **SPIN Plugin**: Required for JSON serialization of complex objects
- **Nashorn Engine**: Required for JavaScript script tasks (Java 15+)
- **Test Profile**: Uses `integrationtest` profile with job execution disabled

## Claude Code Generation Notes

This project was generated from Udemy course transcripts using Claude Code's project-generator skill. The generation was done in 14 chunks, each adding more functionality:

1. **Chunk 1-3**: Core models and basic delegates
2. **Chunk 4-6**: SMS verification and validation logic
3. **Chunk 7-9**: Contract signing and deposit replenishment
4. **Chunk 10-11**: Congratulations processes and DMN
5. **Chunk 12-13**: Integration tests for happy path
6. **Chunk 14**: Error scenario tests and documentation

All BPMN files were generated based on transcript descriptions of visual diagram elements.
