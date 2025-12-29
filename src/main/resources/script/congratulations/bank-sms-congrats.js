/**
 * Bank SMS Congratulations Script
 *
 * This script is executed by the Bank SMS Congrats BPMN process
 * after a 5-second delay following the deposit opening process completion.
 *
 * From the transcript:
 * "So it's very simple. Dear client name. It might be Dmitry maybe.
 * By sending this SMS we want to tell you thank for visiting our bank.
 * Obtaining your ticket might be credit or deposit.
 * We hope that our services have met the highest standards.
 * If you have any questions please feel free to contact us by sending by call.
 * Best regards and your bank team."
 *
 * Variables used:
 * - ticket: The type of service obtained (credit or deposit)
 * - clientName: The name of the client
 */

// Obtain the ticket variable from execution (credit or deposit)
// If ticket is null, default to "your service"
var ticket = execution.getVariable("ticket");
if (ticket == null) {
    ticket = "your service";
}

// Obtain the client name from execution
var clientName = execution.getVariable("clientName");
if (clientName == null) {
    clientName = "Valued Customer";
}

// Build the congratulation SMS message
var smsMessage = "\n" +
    "========================================================\n" +
    "                   BANK SMS CONGRATS\n" +
    "========================================================\n" +
    "\n" +
    "Dear " + clientName + ",\n" +
    "\n" +
    "By sending this SMS we want to tell you thank you\n" +
    "for visiting our bank and obtaining your " + ticket + ".\n" +
    "\n" +
    "We hope that our services have met the highest standards.\n" +
    "\n" +
    "If you have any questions, please feel free to contact us\n" +
    "by calling: +1-800-BANK-HELP\n" +
    "\n" +
    "Best regards,\n" +
    "Your Bank Team\n" +
    "\n" +
    "========================================================\n";

// Print the SMS congratulation message to the log
print("Bank SMS Congrats Script executed successfully!");
print(smsMessage);
