package controller.communication;

import ca.uhn.hl7v2.HL7Exception;
import ca.uhn.hl7v2.model.Message;
import ca.uhn.hl7v2.model.v26.message.BAR_P05;
import ca.uhn.hl7v2.protocol.ReceivingApplication;
import ca.uhn.hl7v2.protocol.ReceivingApplicationException;
import org.jooq.DSLContext;

import java.util.Map;

/**
 * This class handles the processing of HL7 messages of type BAR P05 (Billing Account Receivable).
 * It implements the ReceivingApplication interface to process incoming messages and return an acknowledgment (ACK) message.
 */
public class BARMessageSender implements ReceivingApplication<Message> {

    private final DSLContext context;
    private CommunicationsController controller;

    /**
     * Constructor for BARMessageSender.
     *
     * @param context the DSLContext object for interacting with the database.
     */
    public BARMessageSender(DSLContext context, CommunicationsController controller) {
        this.context = context;
        this.controller = controller;
    }

    /**
     * Processes an incoming BAR P05 message, extracts patient information, and prints it to the console.
     * Additionally, generates and returns an acknowledgment (ACK) message.
     *
     * @param message  the incoming HL7 message.
     * @param metadata additional metadata related to the message.
     * @return the generated acknowledgment (ACK) message.
     * @throws ReceivingApplicationException if there is an error during message processing.
     * @throws HL7Exception                  if the message format is invalid.
     */
    @Override
    public Message processMessage(Message message, Map<String, Object> metadata)
            throws ReceivingApplicationException, HL7Exception {
        try {
            // Check if the message is of type BAR_P05
            if (message instanceof BAR_P05) {
                BAR_P05 barMessage = (BAR_P05) message;

                // Extract patient data from the BAR P05 message
                String patientId = barMessage.getPID().getPatientIdentifierList(0).getIDNumber().getValue();
                System.out.println("Received BAR_P05 message for patient ID: " + patientId);


                // Show BAR message in table
                String messageContent = message.encode();
                System.out.println("Bar-Message in GUI: " + messageContent);
                controller.addBarMessageToTable(messageContent);
            }

            // Generate and return an acknowledgment (ACK) message
            return message.generateACK();
        } catch (Exception e) {
            // Handle any exceptions during processing and throw a detailed error
            e.printStackTrace();
            throw new ReceivingApplicationException("Error processing BAR P05 message", e);
        }
    }

    @Override
    public boolean canProcess(Message message) {
        return message instanceof BAR_P05;
    }
}