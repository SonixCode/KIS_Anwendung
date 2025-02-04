package controller.communication;

import ca.uhn.hl7v2.HL7Exception;
import ca.uhn.hl7v2.model.Message;
import ca.uhn.hl7v2.model.v26.message.ADT_A01;
import ca.uhn.hl7v2.model.v26.segment.PV1;
import ca.uhn.hl7v2.protocol.ReceivingApplication;
import model.db.jooq.tables.Fall;
import model.db.jooq.tables.Patient;
import model.db.jooq.tables.Prozedur;
import com.sun.jdi.IntegerValue;
import model.db.jooq.tables.*;
import model.db.jooq.tables.records.*;
import org.jooq.DSLContext;
import org.jooq.exception.IOException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;


/**
 * This class handles incoming HL7 ADT A01 messages, processes patient, fall,
 * and procedure information, and updates the database accordingly.
 */
public class ADTMessageHandler implements ReceivingApplication<Message> {

    private final DSLContext db;
    private CommunicationsController controller;
    private DSLContext context;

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
            if (patient == null) {
                return createErrorACK(message, "AE", "Patient data is missing or invalid.");
            }

            FallRecord fall = processFall(adtMessage, patient);
            if (patient == null) {
                return createErrorACK(message, "AE", "Patient data is missing or invalid.");
            }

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

            System.err.println("Sending negative ACK: " + errorMessage);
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

        boolean idInTable= db.fetchExists(Ids.IDS, Ids.IDS.KIS_PAT_ID.eq(Integer.valueOf(adt.getPID().getPatientID().getIDNumber().getValue())));
        System.out.println("Pat Id vorhanden: "+ idInTable);
        if (idInTable) {
            System.out.println("Updating patient based on ID entry");
            IdsRecord iD = db.fetchOne(Ids.IDS, Ids.IDS.KIS_PAT_ID.eq(Integer.valueOf(adt.getPID().getPatientID().getIDNumber().getValue())));
            PatientRecord patient = db.fetchOne(Patient.PATIENT, Patient.PATIENT.PATIENTEN_ID.eq(iD.getOpsPatId()));
            mapPatientData(adt, patient);
            patient.store();

            return patient;
        }

        else if(adt.getPID().getAlternatePatientIDPID(0).getIDNumber().getValue() != null) { //extract OPS-ID (PID.4.1 - Id Number)
            System.out.println("Updating Patient based on sent OPS-ID");

            String patientID = adt.getPID().getAlternatePatientIDPID(0).getIDNumber().getValue();
            PatientRecord patient = db.fetchOne(Patient.PATIENT, Patient.PATIENT.PATIENTEN_ID.eq(Integer.valueOf(patientID)));

            mapPatientData(adt, patient);
            patient.store();

            // Check if patient is already in IDs table
            boolean idExists = db.fetchExists(Ids.IDS, Ids.IDS.OPS_PAT_ID.eq(Integer.valueOf(patientID)));
            if(!idExists) {
                /// Create a new entry for the IDs-Table with the KIS-ID (PID.2.1 - Id Number)
                System.out.println("Create a new entry in IDs table");

                String patKISID = String.valueOf(adt.getPID().getPatientID().getIDNumber().getValue()); // KIS-ID
                String patOPSID = String.valueOf(patient.getPatientenId()); // OPS-ID

                IdsRecord patIDs = db.newRecord(Ids.IDS);
                patIDs.setOpsPatId(Integer.valueOf(patOPSID));
                patIDs.setKisPatId(Integer.valueOf(patKISID));
                patIDs.store();
            }
            return patient;
        }
        else {
            // Create a new patient
            System.out.println("Create a new patient");

            PatientRecord patient = db.newRecord(Patient.PATIENT);
            mapPatientData(adt, patient);
            patient.store();

            // Create a new entry for the IDs-Table with the KIS-ID (PID.2.1 - Id Number)
            String patKISID = String.valueOf(adt.getPID().getPatientID().getIDNumber().getValue()); // KIS-ID
            String patOPSID = String.valueOf(patient.getPatientenId()); // OPS-ID

            IdsRecord patIDs = db.newRecord(Ids.IDS);
            patIDs.setOpsPatId(Integer.valueOf(patOPSID));
            patIDs.setKisPatId(Integer.valueOf(patKISID));
            patIDs.store();

            return patient;
        }
    }

    /**
     * Maps data from the HL7 ADT message to the PatientRecord.
     * @param adt HL7 ADT message.
     * @param patient PatientRecord to populate.
     */
    private void mapPatientData(ADT_A01 adt, PatientRecord patient) {
        try {
            patient.setVorname(Optional.ofNullable(adt.getPID().getPatientName(0).getGivenName().getValue()).orElse("KIS"));
            patient.setNachname(Optional.ofNullable(adt.getPID().getPatientName(0).getFamilyName().getSurname().getValue()).orElse("KIS"));
            patient.setGeschlecht(Optional.ofNullable(adt.getPID().getAdministrativeSex().getValue()).orElse("U"));

            // Set Geburtsdatum (Birth Date), default "19000101"
            String birthDate = Optional.ofNullable(adt.getPID().getDateTimeOfBirth().getValue()).orElse("19000101");
            patient.setGeburtsdatum(LocalDate.parse(birthDate, DateTimeFormatter.ofPattern("yyyyMMdd")));

            // Set Adresse
            if (adt.getPID().getPatientAddress(0).getStreetAddress().getStreetOrMailingAddress().getValue() != null) {
                patient.setStrasse(adt.getPID().getPatientAddress(0).getStreetAddress().getStreetOrMailingAddress().getValue());
            }
            if (adt.getPID().getPatientAddress(0).getZipOrPostalCode().getValue() != null) {
                patient.setPlz(adt.getPID().getPatientAddress(0).getZipOrPostalCode().getValue());
            }
            if (adt.getPID().getPatientAddress(0).getCity().getValue() != null) {
                patient.setStadt(adt.getPID().getPatientAddress(0).getCity().getValue());
            }
            if (adt.getPID().getPatientAddress(0).getCountry().getValue() != null) {
                patient.setLand(adt.getPID().getPatientAddress(0).getCountry().getValue());
            }

            // Set Krankenversichertennummer
            if (adt.getPID().getSSNNumberPatient().getValue() != null) patient.setKrankenversichertennr(adt.getPID().getSSNNumberPatient().getValue());
            //TODO Hinweise hinzufügen

            patient.setErstellername(111111);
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
        // Access PV1 segment from HL7 message
        PV1 pv1 = adt.getPV1();

        // Extract IDs from HL7 message
        String visitNumber = pv1.getVisitNumber().getIDNumber().getValue(); // PV1-19 KIS-ID
        String alternateVisitID = pv1.getAlternateVisitID().getIDNumber().getValue(); // PV1-50 OPS-ID

        System.out.println("KIS-ID: "+ visitNumber + " OPS-ID: "+ alternateVisitID);

        FallRecord fall;

        boolean idInTable= db.fetchExists(FallIds.FALL_IDS, FallIds.FALL_IDS.KIS_FALL_ID.eq(Integer.valueOf(visitNumber)));
        System.out.println("Fall Id bereits vorhanden: " + idInTable);
        if(idInTable) {
            System.out.println("Updating case based on ID entry");
            FallIdsRecord iD = db.fetchOne(FallIds.FALL_IDS, FallIds.FALL_IDS.KIS_FALL_ID.eq(Integer.valueOf(visitNumber)));
            fall = db.fetchOne(Fall.FALL, Fall.FALL.FALL_ID.eq(iD.getOpsFallId()));
            mapFallData(adt,fall,patient);
            fall.store();
        }

        else if (visitNumber != null && alternateVisitID != null) {
            // Beide IDs vorhanden oder ID bereits in Tabelle: Fall existiert -> Aktualisieren
            System.out.println("KIS-ID: "+ visitNumber + " OPS-ID: "+ alternateVisitID);

            fall = db.fetchOne(Fall.FALL, Fall.FALL.FALL_ID.eq(Integer.valueOf(alternateVisitID)));

            if (fall == null) {
                throw new IllegalArgumentException("Error: Fall with ID " + alternateVisitID + " not found.");
            }

            mapFallData(adt,fall,patient);
            fall.store();
            System.out.println("Updating existing fall with ID: " + alternateVisitID);

            // Check if case already exists in IDs table, if not, insert a new record
            if (!db.fetchExists(FallIds.FALL_IDS, FallIds.FALL_IDS.OPS_FALL_ID.eq(Integer.valueOf(alternateVisitID)))) {
                FallIdsRecord caseIDs = db.newRecord(FallIds.FALL_IDS);
                caseIDs.setOpsFallId(fall.getFallId());
                caseIDs.setKisFallId(Integer.valueOf(visitNumber));
                caseIDs.store();
            }

        } else if (visitNumber != null) {
            // Only KIS-ID exists: Create a new fall record
            System.out.println("Creating a new fall");

            fall = db.newRecord(Fall.FALL);
            mapFallData(adt, fall, patient);
            fall.store();

            // Insert new entry into Fall-IDs table
            FallIdsRecord caseIDs = db.newRecord(FallIds.FALL_IDS);
            caseIDs.setOpsFallId(fall.getFallId());
            caseIDs.setKisFallId(Integer.valueOf(visitNumber));
            caseIDs.store();

        } else {
            // No valid visit ID found, throw an error
            throw new IllegalArgumentException("No valid visit ID provided in the HL7 message.");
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
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

            // Set Patient ID for the Fall
            fall.setPatientenId(patient.getPatientenId());

            String admitDateTime = Optional.ofNullable(adt.getPV1().getAdmitDateTime().getValue()).orElse("19000101000000"); //Default if not in message: 01.01.1900
            fall.setAufnahmedatum(LocalDateTime.parse(admitDateTime, formatter));

            // Set discharge date if available
            if(adt.getPV1().getDischargeDateTime().getValue() != null) fall.setEntlassungsdatum(LocalDateTime.parse(adt.getPV1().getDischargeDateTime().getValue(), formatter));


            // Set station, defaulting to "Unbekannt" if missing
            fall.setStation(Optional.ofNullable(adt.getPV1().getAssignedPatientLocation().getPointOfCare().getValue())
                    .orElse("Unbekannt"));

            // Set status type, defaulting to "U" if missing
            fall.setStatustyp(Optional.ofNullable(adt.getPV1().getPatientClass().getValue()).orElse("U"));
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
            boolean idInTable= db.fetchExists(DiagnoseIds.DIAGNOSE_IDS,DiagnoseIds.DIAGNOSE_IDS.KIS_DIAG_ID.eq(Integer.valueOf(adt.getDG1(i).getDiagnosisIdentifier().getEntityIdentifier().getValue())));
            if(idInTable) {
                System.out.println("Updating diagnosis based on ID entry");
                DiagnoseIdsRecord iD = db.fetchOne(DiagnoseIds.DIAGNOSE_IDS, DiagnoseIds.DIAGNOSE_IDS.KIS_DIAG_ID.eq(Integer.valueOf(adt.getDG1(i).getDiagnosisIdentifier().getEntityIdentifier().getValue())));
                DiagnoseRecord diagnosis = db.fetchOne(Diagnose.DIAGNOSE, Diagnose.DIAGNOSE.DIAGNOSE_ID.eq(iD.getOpsDiagId()));
                mapDiagnosisData(adt, diagnosis, fall, i);
                diagnosis.store();
            }

            else if(adt.getDG1(i).getDiagnosisIdentifier().getUniversalID().getValue() != null) {
                String diagID = String.valueOf(adt.getDG1(i).getDiagnosisIdentifier().getUniversalID().getValue());
                System.out.println("Found DiagnosisID for updating: " + diagID);
                DiagnoseRecord diagnosis = db.fetchOne(Diagnose.DIAGNOSE,Diagnose.DIAGNOSE.DIAGNOSE_ID.eq(Integer.valueOf(diagID)));
                mapDiagnosisData(adt, diagnosis, fall, i);
                diagnosis.store();

                //check if diagnosis is already in IDs - table
                boolean idExists = db.fetchExists(DiagnoseIds.DIAGNOSE_IDS, DiagnoseIds.DIAGNOSE_IDS.OPS_DIAG_ID.eq(Integer.valueOf(diagID)));
                if(!idExists) {
                    //create a new entry for the Diagnose_IDs-table with the KIS-ID (DG1.20.1 - Entity Identifier)
                    String diagKISID = String.valueOf(adt.getDG1(i).getDiagnosisIdentifier().getEntityIdentifier().getValue()); //KIS-ID
                    String diagOPSID = String.valueOf(adt.getDG1(i).getDiagnosisIdentifier().getUniversalID().getValue()); //OPS - ID
                    DiagnoseIdsRecord diagIDs = db.newRecord(DiagnoseIds.DIAGNOSE_IDS);
                    diagIDs.setOpsDiagId(Integer.valueOf(diagOPSID));
                    diagIDs.setKisDiagId(Integer.valueOf(diagKISID));
                    diagIDs.store();
                }
            }
            else {
                //create a new diagnosis
                DiagnoseRecord diagnosis = db.newRecord(Diagnose.DIAGNOSE);
                mapDiagnosisData(adt, diagnosis, fall, i);
                diagnosis.store();

                //create a new entry for the Diagnose_IDs-table with the KIS-ID (DG1.20.1 - Entity Identifier)
                String diagKISID = String.valueOf(adt.getDG1(i).getDiagnosisIdentifier().getEntityIdentifier().getValue()); //KIS-ID
                DiagnoseIdsRecord diagIDs = db.newRecord(DiagnoseIds.DIAGNOSE_IDS);
                diagIDs.setOpsDiagId(diagnosis.getDiagnoseId());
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
        diagnosis.setIcd10Code(adt.getDG1(index).getDiagnosisCodeDG1().getIdentifier().getValue());

        String freitext ="Diese Diagnose wurde vom KIS geschickt"; //Default if no text was sent
        if(adt.getDG1(index).getDiagnosisCodeDG1().getText().getValue() != null) {
            freitext = adt.getDG1(index).getDiagnosisCodeDG1().getText().getValue();
        }
        diagnosis.setFreitext(freitext);

        String diagnoseDate = "19000101000000";
        if(adt.getDG1(index).getDiagnosisDateTime().getValue() != null) {
            diagnoseDate = adt.getDG1(index).getDiagnosisDateTime().getValue();
        }
        diagnosis.setDiagnoseDatum(LocalDateTime.parse(diagnoseDate, DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));

        String diagStatus = "0";
        if(adt.getDG1(index).getDiagnosisPriority().getValue() != null) {
            diagStatus = adt.getDG1(index).getDiagnosisPriority().getValue();
        }
        diagnosis.setDiagnoseStatus(diagStatus);

        String diagTyp = "U";
        if(adt.getDG1(index).getDiagnosisType().getValue() != null) {
            diagTyp = adt.getDG1(index).getDiagnosisType().getValue();
        }
        diagnosis.setDiagnoseTyp(diagTyp);

        String diagSteller = "1111111";
        if(adt.getDG1(index).getDiagnosingClinician(0).getIDNumber().getValue() != null) {
            diagSteller = adt.getDG1(index).getDiagnosingClinician(0).getIDNumber().getValue();
        }
        diagnosis.setDiagnoseStellerId(Integer.valueOf(diagSteller));

        diagnosis.setErstellername(111111);
    }

    /**
     * Processes procedures from the HL7 ADT message.
     * This method processes each procedure in the HL7 message. It determines whether
     * a procedure already exists in the database (based on the provided procedure code and ID)
     * and updates it if necessary. If the procedure does not exist, a new one is created.
     * @param adt HL7 ADT message.
     * @param fall Associated ProzedurRecord.
     * @throws HL7Exception if an error occurs.
     */
    private void handleProcedures(ADT_A01 adt, FallRecord fall) throws HL7Exception {

        // Erstelle eine neue OP für die Prozeduren
        OperationRecord op = db.newRecord(model.db.jooq.tables.Operation.OPERATION);
        op.setFallId(fall.getFallId()); // Fall-ID aus dem gegebenen Fall
        op.setStation(fall.getStation()); // Station aus dem gegebenen Fall
        op.setOpSaal(1); // Standardwert, da der OP-Saal nicht bekannt ist
        op.setDatum(LocalDate.parse("19000101", DateTimeFormatter.ofPattern("yyyyMMdd"))); // Standardwert: 01.01.1900
        op.setVorbereitungsbeginn(LocalDateTime.of(1900, 1, 1, 0, 0, 0)); // Standardwert: 01.01.1900 00:00:00
        op.setNachbereitungsbeginn(LocalDateTime.of(1900, 1, 1, 0, 0, 0)); // Standardwert: 01.01.1900 00:00:00
        op.setOpEnde(LocalDateTime.of(1900, 1, 1, 0, 0, 0)); // Standardwert: 01.01.1900 00:00:00
        op.setErstellername(111111); // Erstellername ist KIS
        op.setOpBericht("Die Prozeduren von dieser OP wurden vom KIS durchgeführt.");
        op.store();

        String procedureID = null;
        String procedureKISID = null;
        for (int i = 0; i < adt.getPROCEDUREReps(); i++) { // Gehe alle Prozeduren durch

            // IDs aus der HL7-Nachricht auslesen
            String procedureCode = adt.getPROCEDURE(i).getPR1().getProcedureCode().getIdentifier().getValue();
            procedureID = adt.getPROCEDURE(i).getPR1().getProcedureIdentifier().getUniversalID().getValue();
            procedureKISID = adt.getPROCEDURE(i).getPR1().getProcedureIdentifier().getEntityIdentifier().getValue();

            System.out.println("KISID: " + procedureKISID + "OPS-ID: " + procedureID);

            // Überprüfung, ob eine oder zwei IDs gesendet wurden
            boolean idInTable = db.fetchExists(ProzedurIds.PROZEDUR_IDS, ProzedurIds.PROZEDUR_IDS.KIS_PROZEDUR_ID.eq(Integer.valueOf(procedureKISID)));
            System.out.println("Prozedur Id bereits vorhanden: " + idInTable);
            if(idInTable) {
                System.out.println("Updating procedure based on ID entry");
                ProzedurIdsRecord iD = db.fetchOne(ProzedurIds.PROZEDUR_IDS, ProzedurIds.PROZEDUR_IDS.KIS_PROZEDUR_ID.eq(Integer.valueOf(procedureKISID)));
                ProzedurRecord procedure = db.fetchOne(Prozedur.PROZEDUR, Prozedur.PROZEDUR.PROZEDUR_ID.eq(iD.getOpsProzedurId()));
                mapProcedureData(adt, procedure, op, i);
                procedure.store();
            }

            else if (procedureKISID != null && procedureID != null) {
                // Beide IDs vorhanden: Prozedur existiert -> Aktualisieren
                ProzedurRecord procedure = db.fetchOne(Prozedur.PROZEDUR,
                        Prozedur.PROZEDUR.PROZEDUR_ID.eq(Integer.valueOf(procedureID)));

                if (procedure == null) {
                    System.out.println("Error: Procedure with code " + procedureCode + " not found.");
                    throw new IllegalArgumentException("Procedure not found");
                }
                System.out.println("Updating existing procedure with code: " + procedureCode);
                mapProcedureData(adt, procedure, op, i);
                procedure.store();

                //check if procedure exists in id-table
                boolean idExists = db.fetchExists(ProzedurIds.PROZEDUR_IDS, ProzedurIds.PROZEDUR_IDS.OPS_PROZEDUR_ID.eq(Integer.valueOf(procedureID)));
                if(!idExists) {
                    ProzedurIdsRecord prozedurIds = db.newRecord(ProzedurIds.PROZEDUR_IDS);
                    prozedurIds.setOpsProzedurId(Integer.valueOf(procedureID)); // OPS-ID
                    prozedurIds.setKisProzedurId(Integer.valueOf(procedureKISID)); // KIS-ID
                    prozedurIds.store();
                    System.out.println("Created new entry for procedure-id");
                }

            } else if (procedureKISID != null) {
                // Nur eine ID vorhanden: Neue Prozedur erstellen
                System.out.println("Creating a new procedure with code: " + procedureCode);
                ProzedurRecord procedure = db.newRecord(Prozedur.PROZEDUR);
                mapProcedureData(adt, procedure, op, i);
                procedure.store();

                //Neuen Eintrag in der Prozedur_IDs-Tabelle mit der KIS-ID erstellen
                ProzedurIdsRecord prozedurIds = db.newRecord(ProzedurIds.PROZEDUR_IDS);
                prozedurIds.setOpsProzedurId(procedure.getProzedurId()); // OPS-ID
                prozedurIds.setKisProzedurId(Integer.valueOf(procedureKISID)); // KIS-ID
                prozedurIds.store();
                System.out.println("Created new entry for procedure-id");

            } else {
                // Keine gültige ID -> Fehler werfen
                throw new IllegalArgumentException("No valid procedure ID provided in the HL7 message.");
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
    private void mapProcedureData(ADT_A01 adt, ProzedurRecord procedure, OperationRecord op, int index) throws HL7Exception {

        // Extract procedure details
        procedure.setOpId(op.getOpId()); //set OP-ID
        String opsCode = adt.getPROCEDURE(index).getPR1().getProcedureCode().getIdentifier().getValue();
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

        String durchgefuehrtVon = "111111";
        if(adt.getPROCEDURE(index).getROL().getRolePerson(0).getIDNumber() != null) {
            durchgefuehrtVon = adt.getPROCEDURE(index).getROL().getRolePerson(0).getIDNumber().getValue();
        }
        procedure.setDurchgefuehrtVon(Integer.valueOf(durchgefuehrtVon));
        procedure.setErstellername(111111);

        String procedureDescription = adt.getPROCEDURE(index).getPR1().getProcedureCode().getText().getValue();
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