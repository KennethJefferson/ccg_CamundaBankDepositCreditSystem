# Camunda Bank Deposit Credit System

A comprehensive **Camunda BPM 7.22** application demonstrating bank deposit and credit workflows using **Spring Boot 3.3.x**. This project showcases advanced BPMN 2.0 patterns including multi-process orchestration, error handling, message correlation, and DMN decision tables.

## Features

- **Multi-Process Orchestration**: Main process coordinates deposit opening, SMS verification, going home, and congratulations subprocesses
- **Error Boundary Events**: Comprehensive error handling for criminal clients, insufficient funds, and validation failures
- **Message Correlation**: Inter-process communication via message events
- **DMN Decision Tables**: Business rule-driven transport selection
- **Signal Events**: Parallel triggering of congratulation processes
- **JavaScript Script Tasks**: Dynamic logging and notifications
- **Embedded Subprocesses**: Error handling within main process

## Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                    Main Deposit Credit Process                   │
│  ┌──────────┐  ┌────────────┐  ┌──────────────┐  ┌────────────┐ │
│  │Go to Bank│→ │Get Ticket  │→ │Deposit Open  │→ │Going Home  │ │
│  │(User)    │  │(User)      │  │(Call Activity)│  │(Call)      │ │
│  └──────────┘  └────────────┘  └──────┬───────┘  └────────────┘ │
│                                       │                          │
│              ┌────────────────────────┴───────────────────┐     │
│              │         Error Handling Subprocesses         │     │
│              │  • Client Criminal  • Not Enough Money     │     │
│              │  • Operation Interruption                   │     │
│              └─────────────────────────────────────────────┘     │
└─────────────────────────────────────────────────────────────────┘
                                │
        ┌───────────────────────┼───────────────────────┐
        ▼                       ▼                       ▼
┌───────────────┐     ┌─────────────────┐     ┌──────────────┐
│Deposit Opening│     │SMS Verification │     │Going Home    │
│• Passport     │     │• Prepare SMS    │     │• DMN Table   │
│• Choose Dep   │────▶│• Validate Code  │     │• Print Script│
│• Sign Contract│     │• 3 Attempts     │     └──────────────┘
│• Replenish    │     └─────────────────┘
└───────────────┘
        │
        ▼ (Signal)
┌───────────────────────────────────────┐
│       Congratulations Processes        │
│  ┌───────────────┐ ┌────────────────┐ │
│  │Email Congrats │ │ SMS Congrats   │ │
│  │(Timer Delay)  │ │ (Timer Delay)  │ │
│  └───────────────┘ └────────────────┘ │
└───────────────────────────────────────┘
```

## Quick Start

### Prerequisites

- Java 17+
- Maven 3.8+
- IDE with Lombok support (IntelliJ IDEA, Eclipse, VS Code)

### Build and Run

```bash
# Clone the repository
git clone <repository-url>
cd Project_CamundaBankDepositCreditSystem

# Build the project
mvn clean package

# Run the application
mvn spring-boot:run
```

### Access Camunda Web Apps

After starting the application, access:

| Application | URL | Purpose |
|------------|-----|---------|
| Cockpit | http://localhost:8080/camunda/app/cockpit | Process monitoring |
| Tasklist | http://localhost:8080/camunda/app/tasklist | Task management |
| Admin | http://localhost:8080/camunda/app/admin | User administration |

**Default Credentials**: `demo` / `demo`

## Project Structure

```
├── src/main/java/com/example/bankservice/
│   ├── BankServiceApplication.java         # Spring Boot main class
│   ├── controller/BankController.java      # REST endpoints
│   ├── model/                              # Domain models
│   │   ├── Client.java
│   │   ├── Deposit.java
│   │   ├── DepositContract.java
│   │   ├── Passport.java
│   │   └── Wallet.java
│   └── service/                            # Business logic
│       ├── depositdelegate/bank/           # Bank-side delegates
│       ├── depositdelegate/client/         # Client-side delegates
│       └── waydelegate/                    # Transportation delegates
├── src/main/resources/
│   ├── bpmn/                               # BPMN process definitions
│   ├── dmn/                                # DMN decision tables
│   ├── script/                             # JavaScript scripts
│   └── static/form/                        # Camunda forms
└── src/test/java/                          # Test suites
```

## Test Coverage

The project includes comprehensive tests covering multiple scenarios:

### Integration Tests

| Test Class | Scenario |
|------------|----------|
| `DepositEndToEndIntegrationTest` | Happy path - complete flow |
| `DepositEndToEndFullIntegrationTest` | Full process with all subprocesses |
| `ClientWantedByPoliceIntegrationTest` | Criminal client detection |
| `ContractDeclinedIntegrationTest` | 3 contract rejections |
| `NotEnoughMoneyIntegrationTest` | Insufficient funds |
| `SmsVerificationFailureIntegrationTest` | 3 invalid SMS codes |
| `GoingHomeAndCongratsIntegrationTest` | Going home and notifications |

### Unit Tests

| Test Class | Component |
|------------|-----------|
| `ChooseTransportToHomeTest` | DMN decision table |
| `SmsValidationDelegateTest` | SMS code validation |
| `DepositReplenishmentDelegateTest` | Deposit logic |

### Running Tests

```bash
# Run all tests
mvn test

# Run with verification
mvn verify

# Run specific test class
mvn test -Dtest=DepositEndToEndIntegrationTest
```

## Configuration

### application.yaml

```yaml
spring:
  datasource:
    url: jdbc:h2:file:./camunda-h2-database
    username: sa
    password: sa

camunda.bpm:
  admin-user:
    id: demo
    password: demo
    firstName: Demo
  filter:
    create: All tasks
```

### Key Configuration Options

| Property | Description | Default |
|----------|-------------|---------|
| `camunda.bpm.job-execution.enabled` | Enable async job execution | true |
| `camunda.bpm.auto-deployment-enabled` | Auto-deploy BPMN files | true |
| `spring.datasource.url` | Database connection URL | H2 file |

## BPMN Error Codes

| Code | Trigger | Handler |
|------|---------|---------|
| `clientIsCriminal` | Police wanted list match | Run out of bank |
| `notEnoughMoney` | Wallet < deposit minimum | Road to home |
| `noMoreDepositToOpen` | 3 contract declines | Road to home |
| `limitOfVerificationSmsAttemptsExceeded` | 3 invalid SMS codes | Failed message |
| `suddenOperationInterruption` | General failure | Road to home |

## DMN Rules

Transport selection based on wallet balance:

| Money Range | Transport |
|-------------|-----------|
| $0 - $10 | Walking |
| $10 - $20 | City Bus |
| $20 - $30 | Metro |
| $30 - $40 | Taxi |
| > $40 | Rent Car |

## API Endpoints

### Start Process

```bash
POST /api/bank/start
Content-Type: application/json

{
  "clientId": "1",
  "correlationId": "unique-correlation-id"
}
```

## Technology Stack

| Component | Technology |
|-----------|------------|
| Framework | Spring Boot 3.3.3 |
| Workflow Engine | Camunda BPM 7.22 |
| Database | H2 (embedded) |
| Build Tool | Maven |
| Java Version | 17 |
| Testing | JUnit 5, AssertJ |
| Code Generation | Lombok |
| Script Engine | Nashorn 15.4 |

## License

This project is created for educational purposes as part of learning Camunda BPM with Spring Boot.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## Acknowledgments

- Course: "Camunda BPMN - From Zero to Real App With Java & Spring Boot"
- Generated using Claude Code project-generator skill
