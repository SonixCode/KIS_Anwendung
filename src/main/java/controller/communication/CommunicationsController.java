package controller.communication;

import ca.uhn.hl7v2.DefaultHapiContext;
import ca.uhn.hl7v2.HapiContext;
import ca.uhn.hl7v2.app.Connection;
import ca.uhn.hl7v2.app.Initiator;
import ca.uhn.hl7v2.model.v26.message.BAR_P05;
import ca.uhn.hl7v2.model.v26.segment.*;
import ca.uhn.hl7v2.parser.PipeParser;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import model.db.jooq.tables.*;
import model.db.jooq.tables.records.*;
import org.jooq.DSLContext;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

import java.util.List;

/**
 * This class is responsible for the communication between the application and the HL7-Server- The BAR-message is sended here
 */
public class CommunicationsController {

    private DSLContext context;
    private String serverIpAddress;
    private int serverPort;
    private static final int MAX_RETRIES = 5; //Max retry attempts
    private static final int RETRY_INTERVAL_MS = 2000; // Interval betweeen retries in milliseconds

    @FXML
    private TextField communicationsIpAddress; // Field for target address
    @FXML
    private TextField communicationsPort;      // Field for target port
    @FXML
    private ComboBox<String> communicationsObject; // Dropdown for selecting patients
    @FXML
    private TableView<MessageLog> ts;
    @FXML
    private TableView<MessageLog> adtTable;
    @FXML
    private TableView<MessageLog> barTable;
    @FXML
    private TableColumn<MessageLog, String> adtColumn;
    @FXML
    private TableColumn<MessageLog, String> adtDateColumn;
    @FXML
    private TableColumn<MessageLog, String> barColumn;
    @FXML
    private TableColumn<MessageLog, String> barDateColumn;
    @FXML
    private TableColumn<MessageLog, String> barAckColumn;
    @FXML
    private Label serverDetailsLabel;

    /**
     * Constructor for the CommunicationsController.
     *
     * @param context The DSLContext for database interaction.
     * @param serverIpAddress The IP address of the HL7 server.
     * @param serverPort The port of the HL7 server.
     */

    public CommunicationsController(DSLContext context, String serverIpAddress, int serverPort) {
        this.context = context;
        this.serverIpAddress = serverIpAddress;
        this.serverPort = serverPort;
    }
    /**
     * Initializes the GUI components and binds table columns.
     */

    @FXML
	private void initialize() {
        adtColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAdtMessage()));
        adtDateColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate()));

        barColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getBarMessage()));
        barAckColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAckMessage()));
        barDateColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate()));

        System.out.println("Initialize Communications-Tab!");
        loadPatients();
        displayServerDetails();

    }

    /**
     * Displays server details in the GUI.
     */
    public void displayServerDetails() {
        if (serverDetailsLabel != null) {
            serverDetailsLabel.setText("IP-Adresse: " + serverIpAddress + " | Port: " + serverPort);
        } else {
            System.out.println("Server details label not initialized.");
        }
        System.out.println("Server IP Address: " + serverIpAddress);
        System.out.println("Server Port: " + serverPort);
    }


    /**
     * Load patients from the database into the ComboBox.
     */
    private void loadPatients() {
        try {
            List<String> patients = context
                    .select(Patient.PATIENT.PATIENTEN_ID, Patient.PATIENT.NACHNAME, Patient.PATIENT.VORNAME)
                    .from(Patient.PATIENT)
                    .fetch(record -> record.get(Patient.PATIENT.PATIENTEN_ID) + " - " +
                            record.get(Patient.PATIENT.NACHNAME) + ", " +
                            record.get(Patient.PATIENT.VORNAME));

            communicationsObject.getItems().addAll(patients);
            System.out.println("Patients loaded successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load patients.");
        }
    }

    /**
     * Handle the sending of a BAR P05 message.
     */
    @FXML
    private void send() {
        try {
            String targetAddress = communicationsIpAddress.getText();
            String portText = communicationsPort.getText();
            String selectedObject = communicationsObject.getValue();

            if (targetAddress.isEmpty() || portText.isEmpty() || selectedObject == null) {
                System.out.println("Please fill in all fields.");
                return;
            }

            int port = Integer.parseInt(portText);
            String patientId = selectedObject.split(" - ")[0].trim();

            PatientRecord patientData = getPatientDataFromDatabase(Integer.parseInt(patientId));
            if (patientData == null) {
                System.out.println("Patient not found in database.");
                return;
            }

            attemptMessageWithRetries(targetAddress, port, patientData);
            //sendBARMessage(targetAddress, port, patientData);

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error during message sending.");
        }
    }

    /**
     * Attempts to send a BAR message with retries in case of failure.
     *
     * The method will retry sending the message up to the maximum number of attempts (MAX_RETRIES).
     * If all attempts fail, the error is logged using the logRetryFailure method.
     *
     * @param targetAddress The IP address of the target server.
     * @param port The port of the target server.
     * @param patientData The patient data to include in the message.
     */
    private void attemptMessageWithRetries(String targetAddress, int port, PatientRecord patientData) {
        int attempts = 0;
        boolean success = false;

        while (attempts < MAX_RETRIES && !success) {
            try {
                attempts++;
                System.out.println("Attempt " + attempts + " to send the message...");
                sendBARMessage(targetAddress, port, patientData);
                success = true;
            } catch (Exception e) {
                System.err.println("Attempt " + attempts + " failed: " + e.getMessage());

                if (attempts < MAX_RETRIES) {
                    try {
                        Thread.sleep(RETRY_INTERVAL_MS);
                    } catch (InterruptedException interruptedException) {
                        Thread.currentThread().interrupt();
                        System.err.println("Retry sleep interrupted.");
                    }
                } else {
                    System.err.println("Maximum retry attempts reached. Message sending failed.");
                    logRetryFailure(e.getMessage());
                }
            }
        }
    }

    /**
     * Logs a message indicating that retries failed.
     *
     * This method records the failure in the console and updates the TableView (ts) with a log entry
     * indicating that the message transmission failed after all retries. It includes the error message
     * and the timestamp of the failure.
     *
     * @param errorMessage The error message to log.
     */
    private void logRetryFailure(String errorMessage) {
        System.err.println("Message transmission failed after retries: " + errorMessage);

        if (ts != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String formattedDate = LocalDateTime.now().format(formatter);
            MessageLog log = new MessageLog("Retry failed", errorMessage,null, formattedDate);
            ts.getItems().add(log);
        }
    }

    /**
     * Retrieves patient data from the database by patient ID.
     *
     * @param patientId The patient ID.
     * @return The PatientRecord object or null if not found.
     */
    private PatientRecord getPatientDataFromDatabase(int patientId) {
        try {
            return context.fetchOne(Patient.PATIENT, Patient.PATIENT.PATIENTEN_ID.eq(patientId));
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error fetching patient data.");
            return null;
        }
    }

    /**
     * Retrieve case-data from the database.
     */
    private FallRecord getFallDataFromDatabase(int patientID) {
        try {
            //retrieve the case for the given patientID with the latest admit date
            return context.selectFrom(Fall.FALL).where(Fall.FALL.PATIENTEN_ID.eq(patientID)).orderBy(Fall.FALL.AUFNAHMEDATUM.desc()).fetchAny();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error fetching fall data.");
            return null;
        }
    }

    /**
     * Retrieve the ids for a patient from the IDs-table in the database
     * @param patientID the patient we want to retrieve the IDs for
     * @return the ID-Record for the given patient
     */
    private IdsRecord getIdsDataFromDatabase(int patientID) {
        try {
            return context.selectFrom(Ids.IDS).where(Ids.IDS.OPS_PAT_ID.eq(patientID)).fetchAny();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error fetching IDs data.");
            return null;
        }
    }
    /**
     * Retrieve the ids for our case-ID from the fallIds-table in the database
     */
    private FallIdsRecord getFallIds(int fallID) {
        try {
            FallIdsRecord record = context.selectFrom(FallIds.FALL_IDS).where(FallIds.FALL_IDS.OPS_FALL_ID.eq(fallID)).fetchAny();
            if(record == null) {
                System.out.println("Found no entry in FallIDs for this case ID");
            }
            return record;
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error fetching fallIDs data.");
            return null;
        }
    }

    /**
     * Retrieve the IDs for our diagnosis-id from the diagnoseIds-table in the database
     * @param diagnoseID the diagnosis we want to retrieve the IDs for
     * @return the diagnoseID-Record
     */
    private DiagnoseIdsRecord getDiagnoseIds(int diagnoseID) {
        try {
            DiagnoseIdsRecord record = context.selectFrom(DiagnoseIds.DIAGNOSE_IDS).where(DiagnoseIds.DIAGNOSE_IDS.OPS_DIAG_ID.eq(diagnoseID)).fetchAny();
            if(record == null) {
                System.out.println("Found no entry in DiagnoseIDs for this diagnosis ID");
            }
            return record;
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error fetching diagnosisIDs data.");
            return null;
        }
    }

    /**
     * Retrieve the IDs for our procedure-Id from the procedureIDs-table in the database
     * @param procedureID
     * @return
     */
    private ProzedurIdsRecord getProcedureIds(int procedureID) {
        try {
            ProzedurIdsRecord record = context.selectFrom(ProzedurIds.PROZEDUR_IDS).where(ProzedurIds.PROZEDUR_IDS.OPS_PROZEDUR_ID.eq(procedureID)).fetchAny();
            if(record == null) {
                System.out.println("Found no entry in ProzedurIDs for this procedure ID");
            }
            return record;
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error fetching procedurIDs data.");
            return null;
        }
    }

    /**
     * Retrieve diagnose-data from the database.
     */
    private List<DiagnoseRecord> getDiagnosenFromDatabase(int patientId) {
        try {
            // get the current case
            FallRecord fall = context.selectFrom(Fall.FALL)
                    .where(Fall.FALL.PATIENTEN_ID.eq(patientId))
                    .orderBy(Fall.FALL.AUFNAHMEDATUM.desc())
                    .fetchAny(); //fetch the latest case

            if (fall != null) {
                // fetch all diagnosises for this case
                return context.selectFrom(Diagnose.DIAGNOSE)
                        .where(Diagnose.DIAGNOSE.FALL_ID.eq(fall.getFallId()))
                        .fetch(); // returns a list of the diagnosises
            } else {
                System.out.println("Found no case for the patient.");
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error fetching diagnose data.");
            return null;
        }
    }

    /**
     * Retrieve procedure-data from the database.
     */
    private List<ProzedurRecord> getProceduresFromDatabase(int patientId) {
        try {
            //get the latest case for the patient ID
            FallRecord fall = context.selectFrom(Fall.FALL)
                    .where(Fall.FALL.PATIENTEN_ID.eq(patientId))
                    .orderBy(Fall.FALL.AUFNAHMEDATUM.desc())
                    .fetchAny();

            // get the latest OP from the latest case
            OperationRecord op = context.selectFrom(Operation.OPERATION).where(Operation.OPERATION.OP_ID.eq(fall.getFallId())).orderBy(Operation.OPERATION.DATUM.desc()).fetchAny();

            // get a list with procedures with this op-id
            if (op != null) {
                return context.selectFrom(Prozedur.PROZEDUR).where(Prozedur.PROZEDUR.OP_ID.eq(op.getOpId())).fetch();
            } else {
                System.out.println("Found no operation for the patient.");
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error fetching procedur data.");
            return null;
        }
    }

    /**
     * Retrieve staff-data from the database.
     */
    private StammdatenPersonalRecord getDiagnosingClinicianFromDatabase(int diagnoseID) {
        try {
            DiagnoseRecord diagnose = context.selectFrom(Diagnose.DIAGNOSE).where(Diagnose.DIAGNOSE.DIAGNOSE_ID.eq(diagnoseID)).fetchAny();
            StammdatenPersonalRecord diagnoseSteller = context
                    .selectFrom(StammdatenPersonal.STAMMDATEN_PERSONAL)
                    .where(StammdatenPersonal.STAMMDATEN_PERSONAL.PERSONAL_ID.eq(diagnose.getDiagnoseStellerId()))
                    .fetchOne();

            if (diagnoseSteller != null) {
                return diagnoseSteller;
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error fetching diagnosing Clinician.");
            return null;
        }
        return null;
    }

    /**
     * Create and send a BAR P05 message.
     *
     * @param targetAddress The server IP address.
     * @param port The server port.
     * @param patientData The patient data for the BAR message.
     */
    private void sendBARMessage(String targetAddress, int port, PatientRecord patientData) {
        try (HapiContext hl7Context = new DefaultHapiContext()) {
            Connection connection = hl7Context.newClient(targetAddress, port, false);
            Initiator initiator = connection.getInitiator();

            BAR_P05 barMessage = createBARMessage(patientData);
            //System.out.println("Sending BAR_P05 Message:\n" + replaceNewlines(barMessage.encode()));

            var response = initiator.sendAndReceive(barMessage);
            //System.out.println("Received Response:\n" + replaceNewlines(response.encode()));

            String barMessageContent = new PipeParser().encode(barMessage);

            System.out.println("Sending BAR_P05 Message:\n" + replaceNewlines(barMessageContent));

            //var response = initiator.sendAndReceive(barMessage);
            String ackContent = new PipeParser().encode(response);

            System.out.println("Received Response:\n" + ackContent);


            addBarMessageToTable(barMessageContent, extractMsaSegment(ackContent));
            connection.close();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to send BAR P05 message.");
        }
    }


    /**
     * Create a BAR P05 message for the selected patient.
     *
     * @param patient The patient data.
     * @return The BAR P05 message.
     * @throws Exception If message creation fails.
     */
    private BAR_P05 createBARMessage(PatientRecord patient) throws Exception {
        BAR_P05 bar = new BAR_P05();
        bar.initQuickstart("BAR", "P05", "P");

        //MSH
        MSH msh = bar.getMSH();
        msh.getSendingApplication().getNamespaceID().setValue("OPS");
        msh.getReceivingApplication().getNamespaceID().setValue("KIS");

        //PID
        PID pid = bar.getPID();


        pid.getPatientID().getIDNumber().setValue(String.valueOf(patient.getPatientenId())); //OPS-ID (PID.2.1 - Id Number)
        pid.getPatientID().getAssigningAuthority().getNamespaceID().setValue("OPS");
        pid.getAdministrativeSex().setValue(patient.getGeschlecht());
        IdsRecord idsRecord = getIdsDataFromDatabase(patient.getPatientenId()); //KIS-ID (PID.4.1 - Id Number)
        if(idsRecord != null) {
            int kisID = idsRecord.getKisPatId();
            pid.getAlternatePatientIDPID(0).getIDNumber().setValue(String.valueOf(kisID));
        }

        pid.getPatientName(0).getFamilyName().getSurname().setValue(patient.getNachname());
        pid.getPatientName(0).getGivenName().setValue(patient.getVorname());

        if (patient.getGeburtsdatum() != null) {
            String birthDate = patient.getGeburtsdatum().toString().replace("-", "");  // Entfernt das "-"
            pid.getDateTimeOfBirth().setValue(birthDate);  // Format: YYYYMMDD
        }

        if (patient.getPlz() != null) {
            pid.getPatientAddress(0).getZipOrPostalCode().setValue(patient.getPlz());
        }
        if (patient.getStadt() != null) {
            pid.getPatientAddress(0).getCity().setValue(patient.getStadt());
        }
        if (patient.getStrasse() != null) {
            pid.getPatientAddress(0).getStreetAddress().getStreetOrMailingAddress().setValue(patient.getStrasse());
        }
        if (patient.getLand() != null) {
            pid.getPatientAddress(0).getCountry().setValue(patient.getLand());
        }

        if (patient.getKrankenversichertennr() != null) {
            pid.getSSNNumberPatient().setValue(patient.getKrankenversichertennr());
        }

        //EVN
        EVN evn = bar.getEVN();
        evn.getEventTypeCode().setValue("A01"); //A01: Patientenaufnahme
        String recordedDateTime = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        evn.getRecordedDateTime().setValue(recordedDateTime);

        //VISIT
        PV1 pv1 = bar.getVISIT().getPV1(); //PV1.1.2 -Segment (Patient Visit Information)
        //if there are several cases for one patient: send the latest case
        FallRecord fallRecord = getFallDataFromDatabase(patient.getPatientenId());
        //set statustyp for the case
        pv1.getPatientClass().setValue(fallRecord.getStatustyp());


        int caseID = fallRecord.getFallId();
        pv1.getVisitNumber().getIDNumber().setValue(String.valueOf(caseID)); //OPS-ID in pv1.19-Visit Number
        pv1.getVisitNumber().getAssigningAuthority().getNamespaceID().setValue("OPS");
        FallIdsRecord fallIdRecord = getFallIds(fallRecord.getFallId()); //KIS-ID in alternate Visit ID
        if(fallIdRecord != null && fallIdRecord.getKisFallId() != null) {
            int kisID = fallIdRecord.getKisFallId();
            pv1.getAlternateVisitID().getIDNumber().setValue(String.valueOf(kisID));
            pv1.getAlternateVisitID().getAssigningAuthority().getNamespaceID().setValue("KIS");
        }
        pv1.getAssignedPatientLocation().getPointOfCare().setValue(fallRecord.getStation());

        //send admit date of the case
        if (fallRecord != null && fallRecord.getAufnahmedatum() != null) {
            String admitDate = fallRecord.getAufnahmedatum().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            pv1.getAdmitDateTime().setValue(admitDate);
        }
        //send discharge date of case
        if (fallRecord != null && fallRecord.getEntlassungsdatum() != null) {
            String dischargeDate = fallRecord.getEntlassungsdatum().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            pv1.getDischargeDateTime().setValue(dischargeDate);
        }
        //DG1 for diagnoses
        List<DiagnoseRecord> diagnosen = getDiagnosenFromDatabase(patient.getPatientenId());
        if(diagnosen != null) {
            for (int i = 0; i < diagnosen.size(); i++) {
                //create a new DG1-Segment for every diagnosis
                DG1 dg1 = bar.getVISIT().insertDG1(i);
                dg1.getSetIDDG1().setValue(String.valueOf(i));
                DiagnoseRecord diagnose = diagnosen.get(i);
                dg1.getDiagnosisCodeDG1().getIdentifier().setValue(diagnose.getIcd10Code());
                dg1.getDiagnosisType().setValue(diagnose.getDiagnoseTyp());
                dg1.getDiagnosisPriority().setValue(diagnose.getDiagnoseStatus());
                String diagnoseDatum = diagnose.getDiagnoseDatum().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
                dg1.getDg15_DiagnosisDateTime().setValue(diagnoseDatum);
                StammdatenPersonalRecord diagnosingClinician = getDiagnosingClinicianFromDatabase(diagnose.getDiagnoseId());
                if(diagnosingClinician != null) {
                    //dg1.getDg116_DiagnosingClinician(0).getGivenName().setValue(diagnosingClinician.getVorname());
                    //dg1.getDg116_DiagnosingClinician(0).getFamilyName().getSurname().setValue(diagnosingClinician.getNachname());
                    dg1.getDg116_DiagnosingClinician(0).getIDNumber().setValue(String.valueOf(diagnosingClinician.getPersonalId()));
                }
                dg1.getDg120_DiagnosisIdentifier().getEi1_EntityIdentifier().setValue(String.valueOf(diagnose.getDiagnoseId())); //OPS-ID (DG1.20.1 - Entity Identifier)
                DiagnoseIdsRecord diagID = getDiagnoseIds(diagnose.getDiagnoseId());
                if(diagID != null) {
                    int diagIDKIS = diagID.getKisDiagId();
                    dg1.getDg120_DiagnosisIdentifier().getEi3_UniversalID().setValue(String.valueOf(diagIDKIS)); //KIS-ID (DG1.20.3 - Universal Id)
                }

            }
        }


        //PR1 for procedures
        PR1 pr1 = bar.getVISIT().getPROCEDURE().getPR1();
        ROL rol = bar.getVISIT().getPROCEDURE().getROL();
        List<ProzedurRecord> prozeduren = getProceduresFromDatabase(patient.getPatientenId());
        if(prozeduren != null) {
            for (int j = 0; j < prozeduren.size(); j++) {
                pr1.getSetIDPR1().setValue(String.valueOf(j)); //set Procedure-ID
                ProzedurRecord prozedur = prozeduren.get(j);
                pr1.getPr13_ProcedureCode().getIdentifier().setValue(prozedur.getOpsCode()); //set Procedure-Code (OPS-Code)
                String prozedurDatum = prozedur.getProzedurDatum().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
                pr1.getProcedureDateTime().setValue(prozedurDatum); //set Procedure-Date
                pr1.getPr119_ProcedureIdentifier().getEi1_EntityIdentifier().setValue(String.valueOf(prozedur.getProzedurId())); //OPS-ID (PR1.19.1 - Entity Identifier)
                ProzedurIdsRecord prID = getProcedureIds(prozedur.getProzedurId());
                rol.getRolePerson(0).getIDNumber().setValue(String.valueOf(prozedur.getDurchgefuehrtVon()));
                rol.getActionCode().setValue("AD");
                rol.getRoleROL().getIdentifier().setValue("AT");

                if(prID != null) {
                    int prIDKIS = prID.getKisProzedurId();
                    pr1.getPr119_ProcedureIdentifier().getEi3_UniversalID().setValue(String.valueOf(prIDKIS));//KIS-ID(PR1.19.3 - Universal Id)
                }
            }
        }

        return bar;
    }

    /**
     * Adds an ADT message to the ADT table.
     *
     * @param adtMessageContent The ADT message content.
     */
    public void addAdtMessageToTable(String adtMessageContent) {
        if (adtTable != null) {
            Platform.runLater(() -> {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                String formattedDate = LocalDateTime.now().format(formatter);

                MessageLog log = new MessageLog(adtMessageContent, null, null, formattedDate);
                adtTable.getItems().add(log);
            });
            System.out.println("ADT message added to table.");
        } else {
            System.out.println("Error: ADT table is null. Cannot add message.");
        }
    }
    /**
     * Helper-Method so that the created message is shown correctly in the console
     * @param input the message
     * @return the Input
     */
    private static String replaceNewlines(String input) {
        return input.replaceAll("\\r", "\n");
    }

    /**
     * Adds a BAR message and its ACK message to the BAR table.
     *
     * @param barMessageContent The BAR message content.
     * @param ackMessageContent The ACK message content.
     */
    public void addBarMessageToTable(String barMessageContent, String ackMessageContent) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedDate = LocalDateTime.now().format(formatter);

        MessageLog log = new MessageLog(null, barMessageContent, ackMessageContent, formattedDate);
        barTable.getItems().add(log);
    }

    /**
     * Extracts the MSA segment from an HL7 message.
     *
     * @param hl7Message The HL7 message.
     * @return The MSA segment or an empty string if not found.
     */
    private String extractMsaSegment(String hl7Message) {
        try {

            String[] segments = hl7Message.split("\r");

            for (String segment : segments) {
                if (segment.startsWith("MSA")) {
                    return segment;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    /**
     * Add the extracted MSA segment of an ACK message to the BAR Table.

    public void addAckMessageToTable(String ackMessageContent) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedDate = LocalDateTime.now().format(formatter);

        String msaSegment = extractMsaSegment(ackMessageContent);

        if (!ts.getItems().isEmpty()) {
            MessageLog log = ts.getItems().get(0);
            log.setAckMessage(msaSegment);
        } else {
            MessageLog log = new MessageLog(null, null, msaSegment, formattedDate);
            ts.getItems().add(log);
        }

    }
     */


}
