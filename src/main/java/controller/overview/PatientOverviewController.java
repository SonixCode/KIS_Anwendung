package controller.overview;

import controller.overview.cases.CaseOverviewController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.db.jooq.tables.Fall;
import model.db.jooq.tables.Operation;
import model.db.jooq.tables.Patient;
import model.db.jooq.tables.records.PatientRecord;
import org.joda.time.DateTime;
import org.jooq.DSLContext;

import java.util.List;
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

    public PatientOverviewController(CaseOverviewController caseOverviewController, DSLContext context) {
        this.caseOverviewController = caseOverviewController;
        this.context = context;
    }

    @FXML
    private void initialize() {
        System.out.println("Initialize PatientOverviewController!");
        opListPatients.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
    }

    /**
     * handle the selected rows in the patient tabke in the overview Tab
     * @param clickedPatient clicked row
     */
    public void handleRowSelection(PatientRecord clickedPatient) {
        caseOverviewController.fetchForPatient(clickedPatient.getPatientenId());
        System.out.println("Ausgewählter Patient: " + clickedPatient.getVorname() + " " + clickedPatient.getNachname());

    }


    /**
     * fetch  the table with the patient record
     * @param station
     */
    public void fetchForPatient(String station) {
        List<PatientRecord> patients;
        opListPatients.getItems().clear();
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

    /**
     * get the patID from the Pat record
     * @return pat id
     */
    public List<Integer> getPatientIDs(){
        List<Integer> patientIds = patientList.stream()
                .map(PatientRecord::getPatientenId)
                .collect(Collectors.toList());
        System.out.println("Patient IDs: " + patientIds);
        return patientIds;
    }

    /**
     * clear the tables
     */
    public void clearTable(){
        caseOverviewController.fetchForPatient(0);
        caseOverviewController.clearTable();
    }

    /**
     * fetch the table with patients
     * @param patients
     */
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

    /**
     * refresh the table after changes
     * @param patID pat id of the selected Patient
     */
    @FXML
    public void updatePatientTable(Integer patID){
        clearTable();
        fetchForPatient(null);
    }
}


