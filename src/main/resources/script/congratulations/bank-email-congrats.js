/**
 * Bank Email Congratulations Script
 *
 * This script is executed by the Bank Email Congrats BPMN process
 * after a 10-second delay following the deposit opening process completion.
 *
 * From the transcript:
 * "So first of all we have a few variables here the client name and ticket.
 * This variables will be available in the bank email congrats process so we can use it in our script."
 *
 * "So dear client name by this email we want to tell thank you for visiting our bank
 * obtaining your ticket it might be credit or deposit we hope that our services have met
 * the highest standards if you have any question please feel free to contact us by our email
 * best regards your bank team"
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

// Build the congratulation email message
var emailMessage = "\n" +
    "========================================================\n" +
    "                  BANK EMAIL CONGRATS\n" +
    "========================================================\n" +
    "\n" +
    "Dear " + clientName + ",\n" +
    "\n" +
    "By this email we want to tell you thank you for visiting our bank\n" +
    "and obtaining your " + ticket + ".\n" +
    "\n" +
    "We hope that our services have met the highest standards.\n" +
    "\n" +
    "If you have any questions, please feel free to contact us\n" +
    "by our email: support@ourbank.com\n" +
    "\n" +
    "Best regards,\n" +
    "Your Bank Team\n" +
    "\n" +
    "========================================================\n";

// Print the email congratulation message to the log
print("Bank Email Congrats Script executed successfully!");
print(emailMessage);
