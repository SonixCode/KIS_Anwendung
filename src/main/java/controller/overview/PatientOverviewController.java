package controller.overview;

import controller.DatabaseConnection;
import controller.Refreshable;
import controller.overview.cases.CaseOverviewController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.db.jooq.tables.Patient;
import model.db.jooq.tables.records.PatientRecord;
import org.joda.time.DateTime;
import org.jooq.DSLContext;

import java.sql.SQLException;
import java.util.List;

@SuppressWarnings("unused")
public class PatientOverviewController implements Refreshable {
    private DSLContext context;
    private static int selectedPatientID;
    private static PatientRecord selectedPatient;
    private CaseOverviewController caseOverviewController = new CaseOverviewController();

    @FXML
    private ComboBox<?> stations;
    @FXML
    private TableView<PatientRecord> opListPatients;
    @FXML
    private TableColumn<PatientRecord, Integer> pat_ID;
    @FXML
    private TableColumn<PatientRecord, String> nachname;
    @FXML
    private TableColumn<PatientRecord, String> vorname;
    @FXML
    private TableColumn<PatientRecord, DateTime> geburtsdatum;
    @FXML
    private CheckBox opListFilterPostOp;

    @FXML
    private void initialize() {
        System.out.println("Initialize PatientOverviewController!");
        try {
            //Access to Singleton-DSLContext
            context = DatabaseConnection.getInstance().getContext();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to connect to database");
        }
        opListPatients.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        fetchAndSetAll();
    }

    private void handleRowSelection(PatientRecord clickedPatient) {
        selectedPatient = clickedPatient;
        //caseOverviewController.fetchAndSetAll();
        System.out.println("Ausgewählter Patient: " + clickedPatient.getVorname() + " " + clickedPatient.getNachname());
    }


    public static int getSelectedPatientID() {
        if (selectedPatient != null) {
            selectedPatientID = selectedPatient.getPatientenId();
            return selectedPatientID;
        } else
            return 0;
    }

    @Override
    public void fetchAndSetAll() {
        opListPatients.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                System.out.println("CaseOverviewController beim Zugriff: " + caseOverviewController);
                handleRowSelection(newValue);
            }
        });
        try {
            // Fetch patients from the database
            List<PatientRecord> patients = context.selectFrom(Patient.PATIENT).fetchInto(PatientRecord.class);

            // Create an ObservableList to store PatientRecord objects
            ObservableList<PatientRecord> patientList = FXCollections.observableArrayList(patients);

            // Bind TableColumn properties
            pat_ID.setCellValueFactory(new PropertyValueFactory<>("patientenId"));
            nachname.setCellValueFactory(new PropertyValueFactory<>("nachname"));
            vorname.setCellValueFactory(new PropertyValueFactory<>("vorname"));
            geburtsdatum.setCellValueFactory(new PropertyValueFactory<>("geburtsdatum"));

            // Set the items in the TableView
            opListPatients.setItems(patientList);

            System.out.println("Daten erfolgreich in die Übersichtstabelle geladen.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error loading patients into ComboBox.");
        }
    }
}


