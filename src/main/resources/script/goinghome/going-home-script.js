/**
 * Going Home Process Script
 *
 * From the transcript:
 * "Here we just get the client variable from execution we get the transport from
 * execution transport variable that we created here in the DMN diagram we get
 * the transport variable and just print something like client client name going
 * home by transport"
 *
 * This script:
 * 1. Retrieves the client object from process execution
 * 2. Retrieves the transport decision from DMN table result
 * 3. Logs the client going home with chosen transport
 */

// Get client from execution
var client = execution.getVariable("client");

// Get transport decision from DMN result
var transport = execution.getVariable("transport");

// Log the going home message
// From transcript: "client client name going home by transport"
var clientName = client.getName();

print("Hello from going home process");
print(clientName + " going home by " + transport);
