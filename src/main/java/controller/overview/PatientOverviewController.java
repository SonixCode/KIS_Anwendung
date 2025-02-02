package controller.overview;

import controller.overview.cases.CaseOverviewController;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.db.jooq.tables.*;
import model.db.jooq.tables.records.*;
import org.joda.time.DateTime;
import org.jooq.DSLContext;

import javax.swing.*;
import java.util.List;
import java.util.stream.Collectors;

@SuppressWarnings("unused")
public class PatientOverviewController {
    private DSLContext context;
    private final CaseOverviewController caseOverviewController;
    private ObservableList<PatientRecord> patientList;
    private PatientRecord selectedPatTable;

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
    private TableColumn<PatientRecord, String> planung;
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
            planung.setCellValueFactory(cellData -> {
                int value = cellData.getValue().getStorniert();
                System.out.println("Storniert: " + value);
                String displayedValue = (value == 0) ? "aktuell" : "storniert";
                return new SimpleStringProperty(displayedValue);
            });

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

    @FXML
    private void cancelPatient() {
        selectedPatTable = opListPatients.getSelectionModel().getSelectedItem();
        if (selectedPatTable == null){
            JOptionPane.showMessageDialog(null, "Bitte wähle einen Patienten aus!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
        }
        else{
            int result = JOptionPane.showConfirmDialog(
                    null,
                    "Beim Stornieren dieses Patienten werden auch alle zugehörigen Fälle, OPs, Diagnosen und Prozeduren storniert.\nFortfahren?",
                    "Bestätigung",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (result == JOptionPane.YES_OPTION) {
                if (selectedPatTable.getStorniert() == 0) {
                    System.out.println("Patient: " + selectedPatTable.getPatientenId());
                    selectedPatTable.setStorniert((byte) 1);
                    selectedPatTable.store();

                    List<FallRecord> cases = context.selectFrom(Fall.FALL)
                            .where(Fall.FALL.PATIENTEN_ID.eq(selectedPatTable.getPatientenId()))
                            .fetchInto(FallRecord.class);
                    //cancel all cases related to the to be canceled case
                    ObservableList<FallRecord> caseList = FXCollections.observableArrayList(cases);

                    if (!caseList.isEmpty()) {
                        for (FallRecord fallRecord : caseList) {
                            fallRecord.setStorniert((byte) 1);
                            fallRecord.store();

                            List<DiagnoseRecord> diagnosis = context.selectFrom(Diagnose.DIAGNOSE)
                                    .where(Diagnose.DIAGNOSE.FALL_ID.eq(fallRecord.getFallId()))
                                    .fetchInto(DiagnoseRecord.class);
                            //cancel all diagnosis related to the to be canceled case
                            ObservableList<DiagnoseRecord> diagnosisList = FXCollections.observableArrayList(diagnosis);

                            if (!diagnosisList.isEmpty()) {
                                for (DiagnoseRecord diagnoseRecord : diagnosisList) {
                                    diagnoseRecord.setStorniert((byte) 1);
                                    diagnoseRecord.store();
                                }
                            }

                            //cancel all operations related to the to be canceled case
                            List<OperationRecord> operations = context.selectFrom(Operation.OPERATION)
                                    .where(Operation.OPERATION.FALL_ID.eq(fallRecord.getFallId()))
                                    .fetchInto(OperationRecord.class);
                            ObservableList<OperationRecord> opList = FXCollections.observableArrayList(operations);
                            if (!opList.isEmpty()) {
                                for (OperationRecord operationRecord : opList) {
                                    operationRecord.setStorniert((byte) 1);
                                    operationRecord.store();

                                    //cancel all procedures related to the to be canceled operation
                                    List<ProzedurRecord> procedures = context.selectFrom(Prozedur.PROZEDUR)
                                            .where(Prozedur.PROZEDUR.OP_ID.eq(operationRecord.getOpId()))
                                            .fetchInto(ProzedurRecord.class);

                                    ObservableList<ProzedurRecord> procedureList = FXCollections.observableArrayList(procedures);
                                    if (!procedureList.isEmpty()) {
                                        for (ProzedurRecord prozedurRecord : procedureList) {
                                            prozedurRecord.setStorniert((byte) 1);
                                            prozedurRecord.store();
                                        }
                                    }
                                }
                            }

                        }
                    }

                    System.out.println("storniert: " + selectedPatTable.getStorniert());
                    System.out.println("Cancel Case!");

                    updatePatientTable(selectedPatTable.getPatientenId());
                    FallRecord selectedCase = caseOverviewController.getSelectedCase();
                    if (selectedCase != null) {
                        caseOverviewController.updateCaseTable(selectedCase);
                    }
                }
                else{
                    JOptionPane.showMessageDialog(null, "Der Fall ist bereits storniert!", "ACHTUNG", JOptionPane.INFORMATION_MESSAGE);
                };
            }


        };
    }

    @FXML
    public void updatePatientTable(Integer patID){
        clearTable();
        fetchForPatient(null);
    }
}


