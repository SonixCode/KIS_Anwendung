package controller.communication;
import ca.uhn.hl7v2.HL7Exception;
import ca.uhn.hl7v2.model.Message;
import ca.uhn.hl7v2.model.v26.message.ADT_A01;
import ca.uhn.hl7v2.protocol.ReceivingApplication;
import ca.uhn.hl7v2.protocol.ReceivingApplicationException;
import model.db.jooq.tables.records.PatientRecord;
import org.jooq.DSLContext;

import java.util.Map;

public class ADTMessageHandler implements ReceivingApplication<Message> {

    private final DSLContext context;

    public ADTMessageHandler(DSLContext context) {
        this.context = context;
    }

    @Override
    public Message processMessage(Message message, Map<String, Object> metadata)
            throws ReceivingApplicationException, HL7Exception {
        try {
            if (message instanceof ADT_A01) {
                ADT_A01 adtMessage = (ADT_A01) message;

                // Extract patient data from the HL7 message
                String patientId = adtMessage.getPID().getPatientIdentifierList(0).getIDNumber().getValue();
                String vorname = adtMessage.getPID().getPatientName(0).getGivenName().getValue();
                String nachname = adtMessage.getPID().getPatientName(0).getFamilyName().getSurname().getValue();
                String geschlecht = adtMessage.getPID().getAdministrativeSex().getValue();
                String plz = adtMessage.getPID().getPatientAddress(0).getZipOrPostalCode().getValue();
                String stadt = adtMessage.getPID().getPatientAddress(0).getCity().getValue();
                String strasse = adtMessage.getPID().getPatientAddress(0).getStreetAddress().getStreetName().getValue();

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
            }

            // Generate and return an acknowledgment (ACK) message
            return message.generateACK();
        } catch (Exception e) {
            throw new ReceivingApplicationException("Error processing ADT A01 message", e);
        }
    }

    @Override
    public boolean canProcess(Message message) {
        return message instanceof ADT_A01;
    }
}
