package controller.communication;

import ca.uhn.hl7v2.HL7Exception;
import ca.uhn.hl7v2.model.Message;
import ca.uhn.hl7v2.model.v26.message.BAR_P05;
import ca.uhn.hl7v2.protocol.ReceivingApplication;
import ca.uhn.hl7v2.protocol.ReceivingApplicationException;
import org.jooq.DSLContext;

import java.util.Map;

public class BARMessageSender implements ReceivingApplication<Message> {

    private final DSLContext context;
    private CommunicationsController controller;

    public BARMessageSender(DSLContext context) {
        this.context = context;
        this.controller = controller;
    }

    @Override
    public Message processMessage(Message message, Map<String, Object> metadata)
            throws ReceivingApplicationException, HL7Exception {
        try {
            if (message instanceof BAR_P05) {
                BAR_P05 barMessage = (BAR_P05) message;

                // Extract patient data from the BAR P05 message
                String patientId = barMessage.getPID().getPatientIdentifierList(0).getIDNumber().getValue();
                System.out.println("Received BAR_P05 message for patient ID: " + patientId);

                // Show BAR message in table
                String messageContent = message.encode();
                controller.addBarMessageToTable(messageContent);
            }

            // Generate and return an acknowledgment (ACK) message
            return message.generateACK();
        } catch (Exception e) {
            throw new ReceivingApplicationException("Error processing BAR P05 message", e);
        }
    }

    @Override
    public boolean canProcess(Message message) {
        return message instanceof BAR_P05;
    }
}