/**
 * Run Out Of The Bank Script
 *
 * External JavaScript script task executed when a criminal client
 * realizes they've been caught and flees the bank.
 *
 * This script is called from the event subprocess that handles
 * the "client-is-criminal-error" error in the main deposit credit process.
 *
 * It simulates the client's escape attempt after police are called.
 */

// Get the client variable from execution and convert to string for logging
var client = execution.getVariable("client");
var clientName = client.name + " " + client.surname;

// Log the client's escape attempt
print("=================================================================");
print("🏃 CLIENT ESCAPE ATTEMPT!");
print("=================================================================");
print("");
print("The client " + JSON.stringify(clientName) + " turned out to be CRIMINAL");
print("and fled the bank, fearing capture by police who were called.");
print("");
print("He disappeared in the crowd, desperate to avoid arrest.");
print("");
print("Bank security has noted the incident and provided information");
print("to the responding officers.");
print("=================================================================");
