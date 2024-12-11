package controller.communication;

import ca.uhn.hl7v2.DefaultHapiContext;
import ca.uhn.hl7v2.HapiContext;
import ca.uhn.hl7v2.app.Connection;
import ca.uhn.hl7v2.app.Initiator;
import ca.uhn.hl7v2.model.v26.message.BAR_P05;
import ca.uhn.hl7v2.parser.PipeParser;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.db.jooq.tables.Patient;
import model.db.jooq.tables.records.PatientRecord;
import org.jooq.DSLContext;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

import java.util.List;

public class CommunicationsController {

    private DSLContext context;

    @FXML
    private TextField communicationsIpAddress; // Field for target address
    @FXML
    private TextField communicationsPort;      // Field for target port
    @FXML
    private ComboBox<String> communicationsObject; // Dropdown for selecting patients
    @FXML
    private TableView<MessageLog> ts;
    @FXML
    private TableColumn<MessageLog, String> messageColumn;
    @FXML
    private TableColumn<MessageLog, String> dateColumn;
    @FXML
    private TableColumn<MessageLog, String> adtColumn;
    @FXML
    private TableColumn<MessageLog, String> barColumn;




    public CommunicationsController(DSLContext context) {
        this.context = context;
    }

    @FXML
	private void initialize() {
        adtColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAdtMessage()));
        barColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getBarMessage()));
        dateColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate()));

        // Example for testing (delete later)
        ts.getItems().add(new MessageLog("Test ADT Message", "Test BAR", "2024-12-09 12:00:00"));

        System.out.println("Initialize Communications-Tab!");
        loadPatients();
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

            addBarMessageToTable(barMessage.encode());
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
     * Add ADT and BAR messages to the TableView (ts).
     */
    public void addAdtMessageToTable(String adtMessageContent) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedDate = LocalDateTime.now().format(formatter);
        MessageLog log = new MessageLog(adtMessageContent, null, formattedDate);
        ts.getItems().add(log);
    }

    public void addBarMessageToTable(String barMessageContent) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedDate = LocalDateTime.now().format(formatter);
        MessageLog log = new MessageLog(null, barMessageContent, formattedDate);
        ts.getItems().add(log);
    }

}
