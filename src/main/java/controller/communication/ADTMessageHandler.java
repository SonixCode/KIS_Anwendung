package controller.communication;

import ca.uhn.hl7v2.HL7Exception;
import ca.uhn.hl7v2.model.Message;
import ca.uhn.hl7v2.model.v26.message.ADT_A01;
import ca.uhn.hl7v2.protocol.ReceivingApplication;
import model.db.jooq.tables.*;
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

    /**
     * Method for processing the incoming ADT-Message
     * @param message the incoming message
     * @param metadata data
     * @return an ACK
     * @throws HL7Exception
     */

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

            //Check if procedures are included in the message
            if (adtMessage.getPROCEDUREReps() > 0) {
                handleProcedures(adtMessage, fall);
            } else {
                System.out.println("No procedures found in the message");
            }

            //check if diagnoses are included in the message
            if(adtMessage.getDG1Reps()>0) {
                handleDiagnoses(adtMessage, fall);
            } else {
                System.out.println("No diagnoses found in the message");
            }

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
        String firstName = adt.getPID().getPatientName(0).getGivenName().getValue(); //TODO what happens when no name or birthdate is sent in message?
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
        try {
            String firstName = "KIS";
            if (adt.getPID().getPatientName(0).getGivenName().getValue() != null) {
                firstName = adt.getPID().getPatientName(0).getGivenName().getValue();
            }
            patient.setVorname(firstName); //if null, set Default first Name: "KIS"

            String lastName = "KIS";
            if(adt.getPID().getPatientName(0).getFamilyName().getSurname().getValue() != null) {
                lastName = adt.getPID().getPatientName(0).getFamilyName().getSurname().getValue();
            }
            patient.setNachname(lastName); //Default last name: "KIS"

            String gender = "d";
            if(adt.getPID().getAdministrativeSex().getValue() != null) {
                gender = adt.getPID().getAdministrativeSex().getValue();
            }
            patient.setGeschlecht(gender); //Default Gender: "d"

            String birthDate = "19000101";
            if(adt.getPID().getDateTimeOfBirth().getValue() != null) {
                birthDate = adt.getPID().getDateTimeOfBirth().getValue();
            }
            patient.setGeburtsdatum(LocalDate.parse(birthDate, DateTimeFormatter.ofPattern("yyyyMMdd"))); //Default birth date: 01.01.1900

            if(adt.getPID().getPatientAddress(0).getZipOrPostalCode().getValue() != null) {   //check for PLZ
                patient.setPlz(adt.getPID().getPatientAddress(0).getZipOrPostalCode().getValue());
            }
            if(adt.getPID().getPatientAddress(0).getCity().getValue() != null) { //check for city
                patient.setStadt(adt.getPID().getPatientAddress(0).getCity().getValue());
            }
            if(adt.getPID().getPatientAddress(0).getStreetAddress().getStreetName().getValue() != null) { //check for street name
                patient.setStrasse(adt.getPID().getPatientAddress(0).getStreetAddress().getStreetName().getValue());
            }
            patient.setErstellername(111111); //set Erstellername to 111111
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Fehler beim Mapping der Patientendaten: " + e.getMessage());

        }
    }

    /**
     * Processes fall information from the HL7 ADT message.
     * @param adt HL7 ADT message.
     * @param patient Associated PatientRecord.
     * @return Processed FallRecord object.
     */

    private FallRecord processFall(ADT_A01 adt, PatientRecord patient) {
        FallRecord fall = db.newRecord(model.db.jooq.tables.Fall.FALL);
        mapFallData(adt, fall, patient);
        fall.store();

        return fall;

    }

    /**
     * Maps data from the HL7 ADT message to the FallRecord.
     * @param adt HL7 ADT message.
     * @param fall FallRecord to populate.
     * @param patient Associated PatientRecord.
     */
    private void mapFallData(ADT_A01 adt, FallRecord fall, PatientRecord patient) {

        try {

            fall.setPatientenId(patient.getPatientenId()); //set PatID for FallID
            // Define the custom formatter for the date format yyyyMMddHHmmss
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
            // Parse the admit date
            String admitDateTime = "19000101";
            if(adt.getPV1().getAdmitDateTime().getValue() != null) {
                admitDateTime = adt.getPV1().getAdmitDateTime().getValue();
            }
            fall.setAufnahmedatum(LocalDateTime.parse(admitDateTime, formatter)); //Default if not in message: 01.01.1900

            if(adt.getPV1().getDischargeDateTime().getValue() != null) {
                fall.setEntlassungsdatum(LocalDateTime.parse(adt.getPV1().getDischargeDateTime().getValue(), formatter));
            }

            // Get station value from the message
            String stationValue = "Unbekannt"; //Default if no station is sent
            if(adt.getPV1().getAssignedPatientLocation().getFacility().getNamespaceID().getValue() != null) {
                stationValue = adt.getPV1().getAssignedPatientLocation().getFacility().getNamespaceID().getValue();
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
            }
            fall.setStation(stationValue);
            fall.setStatustyp("U");
            fall.setErstellername(111111);
        }
        catch (Exception e) {
            e.printStackTrace();
            System.err.println("Fehler beim Mapping der Falldaten: " + e.getMessage());
        }
    }

    /**
     * Processes diagnoses from the HL7 ADT message. For each diagnosis: check if an OPS-ID is sent by KIS -> update Diagnosis, otherwise create a new diagnosis
     * @param adt HL7 ADT message.
     * @param fall Associated FallRecord.
     * @throws HL7Exception if an error occurs.
     */
    private void handleDiagnoses(ADT_A01 adt, FallRecord fall) throws HL7Exception {
        for (int i = 0; i < adt.getDG1Reps(); i++) {
            //DG1.20.3 - Universal Id for the OPS-ID sent by KIS
            if(adt.getDG1().getDiagnosisIdentifier().getEi3_UniversalID() != null) {
                String diagID = String.valueOf(adt.getDG1().getDiagnosisIdentifier().getEi3_UniversalID());
                DiagnoseRecord diagnosis = db.fetchOne(Diagnose.DIAGNOSE,Diagnose.DIAGNOSE.DIAGNOSE_ID.eq(Integer.valueOf(diagID)));
                mapDiagnosisData(adt, diagnosis, fall, i);
                diagnosis.store();
            }
            else {
                //create a new diagnosis
                DiagnoseRecord diagnosis = db.newRecord(Diagnose.DIAGNOSE);
                mapDiagnosisData(adt, diagnosis, fall, i);
                diagnosis.store();
                //create a new entry for the Diagnose_IDs-table with the KIS-ID (DG1.20.1 - Entity Identifier)
                String diagKISID = String.valueOf(adt.getDG1().getDiagnosisIdentifier().getEi1_EntityIdentifier()); //KIS-ID
                String diagID = String.valueOf(adt.getDG1().getDiagnosisIdentifier().getEi3_UniversalID()); //OPS - ID
                DiagnoseIdsRecord diagIDs = db.newRecord(DiagnoseIds.DIAGNOSE_IDS);
                diagIDs.setOpsDiagId(Integer.valueOf(diagID));
                diagIDs.setKisDiagId(Integer.valueOf(diagKISID));
                diagIDs.store();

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

        diagnosis.setFallId(fall.getFallId());
        diagnosis.setIcd10Code(adt.getDG1(index).getDg13_DiagnosisCodeDG1().getIdentifier().getValue());
        String freitext ="Diese Diagnose wurde vom KIS geschickt"; //Default if no text was sent
        if(adt.getDG1(index).getDg13_DiagnosisCodeDG1().getText().getValue() != null) {
            freitext = adt.getDG1(index).getDg13_DiagnosisCodeDG1().getText().getValue();
        }
        diagnosis.setFreitext(freitext);

        String diagnoseDate = "19000101";
        if(adt.getDG1().getDg15_DiagnosisDateTime().getValue() != null) {
            diagnoseDate = adt.getDG1().getDg15_DiagnosisDateTime().getValue();
        }
        diagnosis.setDiagnoseDatum(LocalDateTime.parse(diagnoseDate, DateTimeFormatter.ofPattern("yyyyMMddss")));

        diagnosis.setDiagnoseStatus(diagnosis.getDiagnoseStatus());

        diagnosis.setDiagnoseStellerId(111111);
        diagnosis.setErstellername(111111);
    }

    /**
     * Processes procedures from the HL7 ADT message.
     * @param adt HL7 ADT message.
     * @param fall Associated ProzedurRecord.
     * @throws HL7Exception if an error occurs.
     */
    private void handleProcedures(ADT_A01 adt, FallRecord fall) throws HL7Exception {

        //create a new OP for the procedures
        OperationRecord op = db.newRecord(model.db.jooq.tables.Operation.OPERATION);
        op.setFallId(fall.getFallId()); //Fall-ID from given case
        op.setStation(fall.getStation()); //Station from given case
        op.setOpSaal(1); //Default because OP-room is not known TODO: check the default value
        op.setDatum(LocalDate.parse("19000101", DateTimeFormatter.ofPattern("yyyyMMdd"))); //Default 01.01.1900
        op.setVorbereitungsbeginn(LocalDateTime.of(1900, 1,1,0,0,0)); //Default 01.01.1900 00:00:00
        op.setNachbereitungsbeginn(LocalDateTime.of(1900, 1,1,0,0,0)); //Default 01.01.1900 00:00:00
        op.setOpEnde(LocalDateTime.of(1900, 1,1,0,0,0)); //Default 01.01.1900 00:00:00
        op.setErstellername(111111); //Erstellername is KIS
        op.setOpBericht("Die Prozeduren von dieser OP wurden vom KIS durchgeführt.");

        for (int i = 0; i < adt.getPROCEDUREReps(); i++) { //gehe alle Prozeduren durch

            /*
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
            }*/
            ProzedurRecord procedure = db.newRecord(Prozedur.PROZEDUR);
            mapProcedureData(adt, procedure,op, i);
            procedure.store();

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
    private void mapProcedureData(ADT_A01 adt, ProzedurRecord procedure, OperationRecord op, int index) throws HL7Exception {

        // Extract procedure details
        procedure.setOpId(op.getOpId()); //set OP-ID
        String opsCode = adt.getPROCEDURE(index).getPR1().getPr13_ProcedureCode().getIdentifier().getValue();
        if (opsCode != null) {
            procedure.setOpsCode(opsCode);
        } else {
            procedure.setOpsCode("0-000"); //Default if OPS-Code is null
        }

        // Map procedure date and time
        String procedureDateValue = "19000101000000"; //default: 01.01.1900 00:00:00
        if (adt.getPROCEDURE(index).getPR1().getProcedureDateTime().getValue() != null) {
            procedureDateValue = adt.getPROCEDURE(index).getPR1().getProcedureDateTime().getValue();
        }
        procedure.setProzedurDatum(LocalDateTime.parse(procedureDateValue, DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));

        procedure.setDurchgefuehrtVon(111111);
        procedure.setErstellername(111111);

        String procedureDescription = adt.getPROCEDURE(index).getPR1().getProcedureDescription().getValue();
        if (procedureDescription != null) {
            procedure.setFreitext(procedureDescription);
        }
    }


    /**
     * Logs the processed HL7 message.
     * @param messageContent HL7 message content.
     */
    private void logMessage(String messageContent) {
        // Logging the message to a database table (if available) or a simple console output
        System.out.println("Processed Message: " + replaceNewlines(messageContent));
    }

    private static String replaceNewlines(String input) {
        return input.replaceAll("\\r", "\n");
    }
}