package controller.communication;

import ca.uhn.hl7v2.HL7Exception;
import ca.uhn.hl7v2.model.Message;
import ca.uhn.hl7v2.model.v26.message.ADT_A01;
import ca.uhn.hl7v2.protocol.ReceivingApplication;
import model.db.jooq.tables.records.*;
import org.jooq.DSLContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * This class handles incoming HL7 ADT A01 messages, processes patient, fall,
 * and procedure information, and updates the database accordingly.
 */
public class ADTMessageHandler implements ReceivingApplication<Message> {

    private static final Logger logger = LogManager.getLogger(ADTMessageHandler.class);
    private final DSLContext context;
    private CommunicationsController controller;

    public ADTMessageHandler(DSLContext context) {
        this.context = context;
        this.controller = controller;
    }

    @Override
    public Message processMessage(Message message, Map<String, Object> metadata)
            throws ReceivingApplicationException, HL7Exception {
        try {
            if (!(message instanceof ADT_A01)) {
                throw new ReceivingApplicationException("Unsupported message type");
            }

            ADT_A01 adtMessage = (ADT_A01) message;

            // Extract patient data from the HL7 message
            String patientId = adtMessage.getPID().getPatientIdentifierList(0).getIDNumber().getValue();
            String vorname = adtMessage.getPID().getPatientName(0).getGivenName().getValue();
            String nachname = adtMessage.getPID().getPatientName(0).getFamilyName().getSurname().getValue();
            String geschlecht = adtMessage.getPID().getAdministrativeSex().getValue();
            String plz = adtMessage.getPID().getPatientAddress(0).getZipOrPostalCode().getValue();
            String stadt = adtMessage.getPID().getPatientAddress(0).getCity().getValue();
            String strasse = adtMessage.getPID().getPatientAddress(0).getStreetAddress().getStreetName().getValue();

            // Log received message
            logger.info("Processing ADT A01 message for patient ID: " + patientId);

            // Check for duplicate patients
            if (context.fetchExists(
                    context.selectOne()
                            .from(model.db.jooq.tables.Patient.PATIENT)
                            .where(model.db.jooq.tables.Patient.PATIENT.PATIENTEN_ID.eq(Integer.valueOf(patientId)))
            )) {
                logger.warn("Patient with ID " + patientId + " already exists in the database.");
                throw new ReceivingApplicationException("Patient already exists in the database");
            }

            // Create a new record in the Patient table
            PatientRecord patientRecord = context.newRecord(model.db.jooq.tables.Patient.PATIENT);
            patientRecord.setPatientenId(Integer.valueOf(patientId));
            patientRecord.setVorname(vorname);
            patientRecord.setNachname(nachname);
            patientRecord.setGeschlecht(geschlecht);
            patientRecord.setPlz(plz);
            patientRecord.setStadt(stadt);
            patientRecord.setStrasse(strasse);
            patientRecord.store();

            // Log successful insertion
            logger.info("Successfully saved patient with ID: " + patientId);

            // Show ADT message in table
            String messageContent = message.encode();
            controller.addAdtMessageToTable(messageContent);

            // Generate and return an acknowledgment (ACK) message
            return message.generateACK();
        } catch (Exception e) {
            logger.error("Error processing ADT A01 message", e);

            // Rethrow exception to handle error logging elsewhere if necessary
            throw new ReceivingApplicationException("Error processing ADT A01 message", e);
        }
    }

    @Override
    public boolean canProcess(Message message) {
        return message instanceof ADT_A01;
    }
}