package controller.overview;

import controller.DatabaseConnection;
import controller.MainController;
import controller.Refreshable;
import controller.admission.AdmissionController;
import controller.admission.CaseController;
import controller.admission.OPController;
import controller.communication.CommunicationsController;
import controller.overview.cases.CaseOverviewController;
import controller.overview.op.OPOverviewController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.db.jooq.tables.Fall;
import model.db.jooq.tables.Operation;
import model.db.jooq.tables.Patient;
import model.db.jooq.tables.records.PatientRecord;
import org.joda.time.DateTime;
import org.jooq.DSLContext;
import util.ControllerInjection;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@SuppressWarnings("unused")
public class PatientOverviewController {
    private DSLContext context;
    private final CaseOverviewController caseOverviewController;
    private ObservableList<PatientRecord> patientList;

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

    public PatientOverviewController(CaseOverviewController caseOverviewController) {
        this.caseOverviewController = caseOverviewController;
    }

    @FXML
    private void initialize() {
        System.out.println("Initialize PatientOverviewController!");
        try {
            context = DatabaseConnection.getInstance().getContext();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Failed to connect to database");
        }
        opListPatients.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
    }

    private void handleRowSelection(PatientRecord clickedPatient) {
        caseOverviewController.fetchForPatient(clickedPatient.getPatientenId());
        System.out.println("Ausgewählter Patient: " + clickedPatient.getVorname() + " " + clickedPatient.getNachname());

    }



    public void fetchForPatient(String station) {
        List<PatientRecord> patients;
        caseOverviewController.fetchForPatient(0);
        opListPatients.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                handleRowSelection(newValue);
            }
        });
        try {
            if (station != null) {
                // Fetch patients from the database
                patients = context.selectDistinct(Patient.PATIENT.fields())
                        .from(Patient.PATIENT)
                        .join(Fall.FALL).on(Patient.PATIENT.PATIENTEN_ID.eq(Fall.FALL.PATIENTEN_ID))
                        .join(Operation.OPERATION).on(Fall.FALL.PATIENTEN_ID.eq(Operation.OPERATION.FALL_ID))
                        .where(Operation.OPERATION.STATION.eq(station))
                        .fetchInto(PatientRecord.class);
            }
            else{
                patients = context.selectFrom(Patient.PATIENT).fetchInto(PatientRecord.class);
            }
            // Create an ObservableList to store PatientRecord objects
            patientList = FXCollections.observableArrayList(patients);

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

    public List<Integer> getPatientIDs(){
        List<Integer> patientIds = patientList.stream()
                .map(PatientRecord::getPatientenId)
                .collect(Collectors.toList());
        System.out.println("Patient IDs: " + patientIds);
        return patientIds;
    }

    public void clearTable(){
        caseOverviewController.fetchForPatient(0);
        caseOverviewController.clearTable();
    }

    public void fetchAndSet(List<PatientRecord> patients){
        caseOverviewController.fetchForPatient(0);
        try{
            patientList = FXCollections.observableArrayList(patients);
            opListPatients.setItems(patientList);

            System.out.println("Daten erfolgreich in die Übersichtstabelle geladen.");}
         catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error loading patients into Table.");
        }
    }
}


