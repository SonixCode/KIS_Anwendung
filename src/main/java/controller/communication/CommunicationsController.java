package controller.communication;

import ca.uhn.hl7v2.DefaultHapiContext;
import ca.uhn.hl7v2.HapiContext;
import ca.uhn.hl7v2.app.Connection;
import ca.uhn.hl7v2.app.Initiator;
import ca.uhn.hl7v2.model.v26.message.BAR_P05;
import ca.uhn.hl7v2.parser.PipeParser;
import controller.DatabaseConnection;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.db.jooq.tables.Patient;
import model.db.jooq.tables.records.PatientRecord;
import org.jooq.DSLContext;

import java.sql.SQLException;
import java.util.List;

public class CommunicationsController {

    @FXML
    private TextField communicationsIpAddress; // Field for target address
    @FXML
    private TextField communicationsPort;      // Field for target port
    @FXML
    private ComboBox<String> communicationsObject; // Dropdown for selecting patients
    @FXML
    private TableView<MessageLog> ts;          // Table for displaying messages

    private DSLContext context;

    /**
     * Initialize the communications tab, connect to the database, and load patients.
     */
    @FXML
    private void initialize() {
        System.out.println("Initialize Communications-Tab!");
        try {
            context = DatabaseConnection.getInstance().getContext();
            loadPatients();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to connect to database.");
        }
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

            sendBARMessage(targetAddress, port, patientData);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error during message sending.");
        }
    }

    /**
     * Retrieve patient data from the database.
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
     * Create and send a BAR P05 message.
     */
    private void sendBARMessage(String targetAddress, int port, PatientRecord patientData) {
        try (HapiContext hl7Context = new DefaultHapiContext()) {
            Connection connection = hl7Context.newClient(targetAddress, port, false);
            Initiator initiator = connection.getInitiator();

            BAR_P05 barMessage = createBARMessage(patientData);
            System.out.println("Sending BAR_P05 Message:\n" + new PipeParser().encode(barMessage));

            var response = initiator.sendAndReceive(barMessage);
            System.out.println("Received Response:\n" + new PipeParser().encode(response));

            addMessageToTable(barMessage.encode());
            connection.close();
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to send BAR P05 message.");
        }
    }

    /**
     * Create a BAR P05 message for the selected patient.
     */
    private BAR_P05 createBARMessage(PatientRecord patient) throws Exception {
        BAR_P05 bar = new BAR_P05();
        bar.initQuickstart("BAR", "P05", "P");

        bar.getMSH().getSendingApplication().getNamespaceID().setValue("TestApp");
        bar.getMSH().getReceivingApplication().getNamespaceID().setValue("Hospital");

        bar.getPID().getPatientIdentifierList(0).getIDNumber().setValue(String.valueOf(patient.getPatientenId()));
        bar.getPID().getPatientName(0).getFamilyName().getSurname().setValue(patient.getNachname());
        bar.getPID().getPatientName(0).getGivenName().setValue(patient.getVorname());
        bar.getPID().getAdministrativeSex().setValue(patient.getGeschlecht());
        if (patient.getPlz() != null) {
            bar.getPID().getPatientAddress(0).getZipOrPostalCode().setValue(patient.getPlz());
        }
        if (patient.getStadt() != null) {
            bar.getPID().getPatientAddress(0).getCity().setValue(patient.getStadt());
        }
        if (patient.getStrasse() != null) {
            bar.getPID().getPatientAddress(0).getStreetAddress().getStreetName().setValue(patient.getStrasse());
        }

        return bar;
    }

    /**
     * Add a message to the TableView (ts).
     */
    private void addMessageToTable(String messageContent) {
        MessageLog log = new MessageLog(messageContent, java.time.LocalDateTime.now().toString());
        ts.getItems().add(log);
    }
}
