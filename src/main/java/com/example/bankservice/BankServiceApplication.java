package com.example.bankservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot application entry point for Bank Service Application.
 * This application integrates Camunda BPM for workflow management.
 *
 * Features:
 * - Camunda Process Engine for BPMN workflow execution
 * - REST API for process interaction
 * - Web Apps (TaskList, Cockpit, Admin) for UI access
 * - H2 Database for persistence
 */
@SpringBootApplication
public class BankServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankServiceApplication.class, args);
    }
}
