/**
 * Call Police Script
 *
 * External JavaScript script task executed when a client is identified as criminal.
 * Bank worker calls the police station when validation reveals the client is wanted.
 *
 * This script is called from the deposit-opening BPMN process when:
 * - isCriminal = true (client is wanted by police)
 *
 * After execution, the process throws a "client-is-criminal-error" error
 * which is caught by an event subprocess.
 */

// Get the client variable from execution and convert to string for logging
var client = execution.getVariable("client");
var clientName = client.name + " " + client.surname;

// Log that the bank is calling police
print("=================================================================");
print("🚨 CALLING TO THE POLICE!");
print("Since client " + JSON.stringify(clientName) + " is CRIMINAL");
print("=================================================================");
print("");
print("Bank security has identified a wanted individual.");
print("Alerting local authorities immediately...");
print("");
