package controller.communication;

import ca.uhn.hl7v2.HL7Exception;
import ca.uhn.hl7v2.model.Message;
import ca.uhn.hl7v2.model.v26.message.ADT_A01;
import ca.uhn.hl7v2.protocol.ReceivingApplication;
import model.db.jooq.tables.Patient;
import model.db.jooq.tables.records.*;
import org.jooq.DSLContext;
import org.jooq.exception.IOException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * This class handles incoming HL7 ADT A01 messages, processes patient, fall,
 * and procedure information, and updates the database accordingly.
 */
public class ADTMessageHandler implements ReceivingApplication<Message> {

    private final DSLContext db;
    private CommunicationsController controller;

    /**
     * Constructor for ADTMessageHandler.
     * @param db DSLContext for database interaction.
     */
    public ADTMessageHandler(DSLContext db, CommunicationsController controller) {
        this.db = db;
        this.controller = controller;

    }

    @Override
    public boolean canProcess(Message message) {
        System.out.println("canProcess");
        return message instanceof ADT_A01;
    }

    @Override
    public Message processMessage(Message message, Map<String, Object> metadata) throws HL7Exception {
        if (!(message instanceof ADT_A01)) {
            return createErrorACK(message, "AR", "Unsupported message type. Expected ADT_A01.");
        }

        ADT_A01 adtMessage = (ADT_A01) message;

        try {
            // Extract patient and admission details
            PatientRecord patient = processPatient(adtMessage);
            FallRecord fall = processFall(adtMessage, patient);
            handleDiagnoses(adtMessage, fall);

            /**
             * Check if procedures are included in the message
             */
            if (adtMessage.getPROCEDUREReps() > 0) {

                // Retrieve or create a ProzedurRecord for storing procedure data
                ProzedurRecord prozedurRecord = db.fetchOne(model.db.jooq.tables.Prozedur.PROZEDUR,
                        model.db.jooq.tables.Prozedur.PROZEDUR.OP_ID.eq(fall.getFallId()));

                if (prozedurRecord == null) {
                    // Create a new ProzedurRecord if it doesn't exist
                    prozedurRecord = db.newRecord(model.db.jooq.tables.Prozedur.PROZEDUR);
                    prozedurRecord.setOpId(fall.getFallId());
                    prozedurRecord.store();
                }

                // Handle procedures from the message
                handleProcedures(adtMessage, prozedurRecord);

            }
            //else {
                // Optionally, log that no procedures were found
                //System.out.println("No procedures found in the message. Skipping procedure handling.");
            //}

            // Process diagnoses and procedures
            //handleDiagnoses(adtMessage, fall);
            //handleProcedures(adtMessage, prozedurRecord);

            // Log the processed message
            logMessage(message.toString());

            //show ADT-Message in Table
            String messageContent = message.encode();
            controller.addAdtMessageToTable(messageContent);

            // Return an acknowledgment message
            return message.generateACK();
        } catch (Exception e) {
            e.printStackTrace();
            // Log the error
            logErrorMessage(e.getMessage());
            // Return an error ACK
            return createErrorACK(message, "AE", "Error processing message: " + e.getMessage());
        }
    }

    /**
     * Creates an ACK message with an error status and error description.
     *
     * @param originalMessage The original HL7 message.
     * @param acknowledgmentCode The acknowledgment code ("AE" for error, "AR" for rejection).
     * @param errorMessage The error message to include in the ACK.
     * @return A Message object representing the ACK with the error.
     * @throws HL7Exception If there is an issue generating the ACK.
     */
    private Message createErrorACK(Message originalMessage, String acknowledgmentCode, String errorMessage) throws HL7Exception {
        try {
            // Generate the base ACK message
            Message ack = originalMessage.generateACK();

            // Access the MSA segment
            ca.uhn.hl7v2.model.v26.segment.MSA msa = (ca.uhn.hl7v2.model.v26.segment.MSA) ack.get("MSA");
            msa.getAcknowledgmentCode().setValue(acknowledgmentCode); // Set acknowledgment code (e.g., "AA", "AE", "AR")
            msa.getTextMessage().setValue(errorMessage); // Set the error message

            return ack;
        } catch (IOException e) {
            throw new HL7Exception("Failed to generate ACK: " + e.getMessage(), e);
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Logs an error message to the console or database.
     *
     * @param errorMessage The error message to log.
     */
    private void logErrorMessage(String errorMessage) {
        System.err.println("Error: " + errorMessage);
    }


    /**
     * Processes patient information from the HL7 ADT message.
     * @param adt HL7 ADT message.
     * @return Processed PatientRecord object.
     */
    private PatientRecord processPatient(ADT_A01 adt) {
        //extract name and birthdate from the message to check if the patient already exists in our database
        String firstName = adt.getPID().getPatientName(0).getGivenName().getValue();
        String lastName = adt.getPID().getPatientName(0).getFamilyName().getSurname().getValue();
        String birthDate = adt.getPID().getDateTimeOfBirth().getValue();

        PatientRecord patient = db.fetchOne(
                model.db.jooq.tables.Patient.PATIENT,
                Patient.PATIENT.VORNAME.eq(firstName)
                        .and(Patient.PATIENT.NACHNAME.eq(lastName))
                        .and(Patient.PATIENT.GEBURTSDATUM.eq(LocalDate.parse(birthDate, DateTimeFormatter.ofPattern("yyyyMMdd"))))
        );
        if (patient == null) {
            // Create a new patient record if it doesn't exist
            patient = db.newRecord(model.db.jooq.tables.Patient.PATIENT);
            mapPatientData(adt, patient);
            patient.store();
        } else {
            // Update existing patient record
            mapPatientData(adt, patient);
            patient.update();
        }

        return patient;
    }

    /**
     * Maps data from the HL7 ADT message to the PatientRecord.
     * @param adt HL7 ADT message.
     * @param patient PatientRecord to populate.
     */
    private void mapPatientData(ADT_A01 adt, PatientRecord patient) {
        // Extract and map patient details
        patient.setVorname(adt.getPID().getPatientName(0).getGivenName().getValue());
        patient.setNachname(adt.getPID().getPatientName(0).getFamilyName().getSurname().getValue());
        patient.setGeschlecht(adt.getPID().getAdministrativeSex().getValue());
        patient.setGeburtsdatum(LocalDate.parse(adt.getPID().getDateTimeOfBirth().getValue().substring(0, 8), DateTimeFormatter.ofPattern("yyyyMMdd")));
        patient.setPlz(adt.getPID().getPatientAddress(0).getZipOrPostalCode().getValue());
        patient.setStadt(adt.getPID().getPatientAddress(0).getCity().getValue());
        patient.setStrasse(adt.getPID().getPatientAddress(0).getStreetAddress().getStreetName().getValue());
        patient.setErstellername(111111);
    }

    /**
     * Processes fall information from the HL7 ADT message.
     * @param adt HL7 ADT message.
     * @param patient Associated PatientRecord.
     * @return Processed FallRecord object.
     */
    private FallRecord processFall(ADT_A01 adt, PatientRecord patient) {
        String fallId = adt.getPV1().getVisitNumber().getIDNumber().getValue();
        FallRecord fall = db.fetchOne(model.db.jooq.tables.Fall.FALL,
                model.db.jooq.tables.Fall.FALL.FALL_ID.eq(Integer.valueOf(fallId)));

        if (fall == null) {
            // Create a new fall record if it doesn't exist
            fall = db.newRecord(model.db.jooq.tables.Fall.FALL);
            mapFallData(adt, fall, patient);
            fall.store();
        } else {
            // Update existing fall record
            mapFallData(adt, fall, patient);
            fall.update();
        }

        return fall;
    }

    /**
     * Maps data from the HL7 ADT message to the FallRecord.
     * @param adt HL7 ADT message.
     * @param fall FallRecord to populate.
     * @param patient Associated PatientRecord.
     */
    private void mapFallData(ADT_A01 adt, FallRecord fall, PatientRecord patient) {
        // Map admission and discharge details
        fall.setFallId(Integer.valueOf(adt.getPV1().getVisitNumber().getIDNumber().getValue()));
        fall.setPatientenId(patient.getPatientenId());
        // Define the custom formatter for the date format yyyyMMddHHmmss
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

        // Parse the admit date
        String admitDateTime = adt.getPV1().getAdmitDateTime().getValue();
        fall.setAufnahmedatum(LocalDateTime.parse(admitDateTime, formatter));

        // Parse the discharge date if it's not null
        String dischargeDateTime = adt.getPV1().getDischargeDateTime().getValue();
        if (dischargeDateTime != null) {
            fall.setEntlassungsdatum(LocalDateTime.parse(dischargeDateTime, formatter));
        }

        // Get station value from the message
        String stationValue = adt.getPV1().getAssignedPatientLocation().getFacility().getNamespaceID().getValue();

        // Check if the station already exists in the database
        model.db.jooq.tables.records.StammdatenStationRecord station = db.fetchOne(model.db.jooq.tables.StammdatenStation.STAMMDATEN_STATION,
                model.db.jooq.tables.StammdatenStation.STAMMDATEN_STATION.STATION.eq(stationValue));

        if (station == null) {
            // If the station doesn't exist, create a new station
            station = db.newRecord(model.db.jooq.tables.StammdatenStation.STAMMDATEN_STATION);
            station.setStation(stationValue);
            station.setBezeichnung("vom KIS übernommen");
            station.store();  // Store the new station
        }

        fall.setStation(adt.getPV1().getAssignedPatientLocation().getFacility().getNamespaceID().getValue());
        fall.setErstellername(111111);
    }

    /**
     * Processes diagnoses from the HL7 ADT message.
     * @param adt HL7 ADT message.
     * @param fall Associated FallRecord.
     * @throws HL7Exception if an error occurs.
     */
    private void handleDiagnoses(ADT_A01 adt, FallRecord fall) throws HL7Exception {
        for (int i = 0; i < adt.getDG1Reps(); i++) {
            String diagnosisCode = adt.getDG1(i).getDg13_DiagnosisCodeDG1().getIdentifier().getValue();
            DiagnoseRecord diagnosis = db.fetchOne(model.db.jooq.tables.Diagnose.DIAGNOSE,
                    model.db.jooq.tables.Diagnose.DIAGNOSE.FALL_ID.eq(fall.getFallId())
                            .and(model.db.jooq.tables.Diagnose.DIAGNOSE.ICD10_CODE.eq(diagnosisCode)));

            if (diagnosis == null) {
                // Create a new diagnosis record if it doesn't exist
                diagnosis = db.newRecord(model.db.jooq.tables.Diagnose.DIAGNOSE);
            }

            mapDiagnosisData(adt, diagnosis, fall, i);

            if (diagnosis.changed()) {
                diagnosis.store();
            }
        }
    }

    /**
     * Maps data from the HL7 ADT message to the DiagnoseRecord.
     * @param adt HL7 ADT message.
     * @param diagnosis DiagnoseRecord to populate.
     * @param fall Associated FallRecord.
     * @param index Index of the diagnosis in the message.
     * @throws HL7Exception if an error occurs.
     */
    private void mapDiagnosisData(ADT_A01 adt, DiagnoseRecord diagnosis, FallRecord fall, int index) throws HL7Exception {
        // Map diagnosis details, including ICD10 code and timestamp
        diagnosis.setFallId(fall.getFallId());
        diagnosis.setIcd10Code(adt.getDG1(index).getDg13_DiagnosisCodeDG1().getIdentifier().getValue());
        diagnosis.setFreitext(adt.getDG1(index).getDg13_DiagnosisCodeDG1().getText().getValue());
        diagnosis.setDiagnoseDatum(LocalDateTime.now());
        diagnosis.setStatustyp("Aktiv");
        diagnosis.setDiagnoseStellerId(111111);
        diagnosis.setErstellername(111111);
    }

    /**
     * Processes procedures from the HL7 ADT message.
     * @param adt HL7 ADT message.
     * @param op Associated ProzedurRecord.
     * @throws HL7Exception if an error occurs.
     */
    private void handleProcedures(ADT_A01 adt, ProzedurRecord op) throws HL7Exception {
        for (int i = 0; i < adt.getPROCEDUREReps(); i++) {

            String procedureCode = adt.getPROCEDURE(i).getPR1().getPr13_ProcedureCode().getIdentifier().getValue();

            ProzedurRecord procedure = db.fetchOne(model.db.jooq.tables.Prozedur.PROZEDUR,
                    model.db.jooq.tables.Prozedur.PROZEDUR.OP_ID.eq(op.getOpId())
                            .and(model.db.jooq.tables.Prozedur.PROZEDUR.OPS_CODE.eq(procedureCode)));

            if (procedure == null) {
                // Create a new procedure record if it doesn't exist
                procedure = db.newRecord(model.db.jooq.tables.Prozedur.PROZEDUR);
            }

            mapProcedureData(adt, procedure, op, i);

            if (procedure.changed()) {
                System.out.println("OPS_Code: " + procedure.getOpsCode());
                procedure.store();
            }
        }
    }

    /**
     * Maps data from the HL7 ADT message to the ProzedurRecord.
     * @param adt HL7 ADT message.
     * @param procedure ProzedurRecord to populate.
     * @param op Associated ProzedurRecord.
     * @param index Index of the procedure in the message.
     * @throws HL7Exception if an error occurs.
     */
    private void mapProcedureData(ADT_A01 adt, ProzedurRecord procedure, ProzedurRecord op, int index) throws HL7Exception {
        // Extract procedure details
        /**
        String procedureOPSCode = adt.getPROCEDURE(index).getPR1().getPr13_ProcedureCode().getIdentifier().getValue();
        System.out.println("Extracted OPS_Code: " + procedureOPSCode);
        if (procedureOPSCode != null && !procedureOPSCode.isEmpty()) {
            procedure.setOpsCode(procedureOPSCode);
        }
        else {
            procedure.setOpsCode("0-000");
        }
         */

        procedure.setOpsCode("0-000");


        // Map procedure date and time
        String procedureDateValue = adt.getPROCEDURE(index).getPR1().getProcedureDateTime().getValue();
        if (procedureDateValue != null) {
            procedure.setProzedurDatum(LocalDateTime.parse(procedureDateValue, DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        }

        procedure.setDurchgefuehrtVon(111111);

        String procedureDescription = adt.getPROCEDURE(index).getPR1().getProcedureDescription().getValue();
        if (procedureDescription != null) {
            procedure.setFreitext(procedureDescription);
        }

        procedure.setErstellername(111111);
        procedure.setOpId(op.getOpId());
    }


    /**
     * Logs the processed HL7 message.
     * @param messageContent HL7 message content.
     */
    private void logMessage(String messageContent) {
        // Logging the message to a database table (if available) or a simple console output
        System.out.println("Processed Message: " + messageContent);
    }
}