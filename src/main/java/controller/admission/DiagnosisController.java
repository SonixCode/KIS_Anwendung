package controller.admission;


import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import model.db.jooq.tables.*;
import javafx.stage.Stage;
import model.db.jooq.tables.Diagnose;
import model.db.jooq.tables.Operation;
import model.db.jooq.tables.records.DiagnoseRecord;
import org.jooq.DSLContext;
import util.DateTimeSelector;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static controller.LoginController.userID;
import static org.jooq.impl.DSL.max;

public class DiagnosisController {

    @FXML
    private GridPane gridPane;

    @FXML
    private Label diagnosisId;

    @FXML
    private ComboBox<Integer> caseIDComboBox;

    @FXML
    private Label creationDate;

    @FXML
    private Label creatorNameLabel;

    @FXML
    private Label changeUser;

    @FXML
    private Label changeDate;

    @FXML
    private DateTimeSelector diagnosisDate;

    @FXML
    private ComboBox<Integer> diagnosisIssuerIdComboBox;

    @FXML
    private TextArea freeText;

    @FXML
    private ComboBox<String> icd10CodeComboBox;

    @FXML
    private ComboBox<Integer> opIDComboBox;

    @FXML
    private ComboBox<String> statusTypeComboBox;
    @FXML
    private ComboBox<String> DiagnosisStatusComboBox;


    private final DSLContext context;
    private Integer patientId;
    private Integer fallID;
    private Integer diagnosis_Id;
    private controller.overview.cases.DiagnosisController diagnosisController_Overview;
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public DiagnosisController(DSLContext context) {
        this.context = context;
    }

    /**
     * Constructor to initialize DiagnosisController with patient ID and database context.
     *
     * @param patientId The patient ID associated with the diagnosis.
     * @param context   The DSLContext for database interactions.
     */
    public DiagnosisController(Integer patientId, DSLContext context) {
        this.context = context;
        this.patientId = patientId;
    }

    public DiagnosisController(Integer patientId, int fallID, DSLContext context) {
        this.context = context;
        this.patientId = patientId;
        this.fallID = fallID;
    }

    /**
     * this one for editing in the overview table
     * @param context context
     * @param diagnosis_Id the ID of the row clicked in the table
     */
    public DiagnosisController(DSLContext context, Integer diagnosis_Id, controller.overview.cases.DiagnosisController diagnosisController_Overview ) {
        this.context = context;
        this.diagnosis_Id = diagnosis_Id;
        this.diagnosisController_Overview = diagnosisController_Overview;
    }

    /**
     * Initializes the controller and loads relevant data into ComboBoxes.
     */
    @FXML
    private void initialize() {
        // this one is to load the data of diagnosis once one wants to edite
        if (diagnosis_Id != null){ //editing in overview
            loadDiagnosisDetails(diagnosis_Id);
            loadAenderung();
        }

        else if (patientId != null) {
            if(fallID != null){
                loadAenderung();
            }
            removeRow(11);
            removeRow(11);
            loadPatCaseAndOpIDs(patientId);
            loadErstellung();
        }
        else {
            removeRow(11);
            removeRow(11);
            loadCaseAndOpIDs();

            loadErstellung();
            System.out.println("Patient ID is null; cannot load Case and OP IDs.");
        }
        loadNextDiagnosisID();
        loadDiagnosisIssuerIDs();
        loadICD10Codes();
        loadDiagnosisTypes();
        loadPersonalIDsForComboBox(diagnosisIssuerIdComboBox);
        loadDiagnosisStatus();
    }

    /**
     * temporary remove a row from the grid
     * @param rowIndex index of the row in the grid
     */

    public void removeRow(int rowIndex) {
        gridPane.getChildren().removeIf(child -> {
            Integer row = GridPane.getRowIndex(child);
            return row != null && row == rowIndex;
        });

        for (Node child : gridPane.getChildren()) {
            Integer currentRow = GridPane.getRowIndex(child);
            if (currentRow != null && currentRow > rowIndex) {
                GridPane.setRowIndex(child, currentRow - 1);
            }
        }
    }

    /**
     * Loads diagnosis details for the given Diagnose ID and populates the UI fields.
     *
     * @param diagnoseId The ID of the diagnosis to load.
     */
    private void loadDiagnosisDetails(int diagnoseId) {
        try {
            DiagnoseRecord diagnosisRecord = context.selectFrom(Diagnose.DIAGNOSE)
                    .where(Diagnose.DIAGNOSE.DIAGNOSE_ID.eq(diagnoseId))
                    .fetchOne();

            if (diagnosisRecord != null) {
                diagnosisId.setText(String.valueOf(diagnosisRecord.getDiagnoseId()));
                caseIDComboBox.setValue(diagnosisRecord.getFallId());
                opIDComboBox.setValue(diagnosisRecord.getOpId());
                diagnosisDate.setLocalDateTime(diagnosisRecord.getDiagnoseDatum());
                diagnosisIssuerIdComboBox.setValue(diagnosisRecord.getDiagnoseStellerId());
                icd10CodeComboBox.setValue(diagnosisRecord.getIcd10Code());
                freeText.setText(diagnosisRecord.getFreitext());
                String formattedDate = diagnosisRecord.getErstellungsdatum().format(formatter);
                creationDate.setText(formattedDate);
                creatorNameLabel.setText(String.valueOf(diagnosisRecord.getErstellername()));
                statusTypeComboBox.setValue(diagnosisRecord.getDiagnoseTyp());
                DiagnosisStatusComboBox.setValue(diagnosisRecord.getDiagnoseStatus());

                System.out.println("Diagnosis details loaded successfully for Diagnose ID: " + diagnoseId);
            } else {
                System.out.println("No diagnosis record found for Diagnose ID: " + diagnoseId);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error loading diagnosis details for Diagnose ID: " + diagnoseId);
        }
    }


    /**
     * load the next Diagnosis id in case of creating a new one
     */
    private void loadNextDiagnosisID () {
        try {
            Integer maxDiagnosisId = context.select(max(Diagnose.DIAGNOSE.DIAGNOSE_ID))
                    .from(Diagnose.DIAGNOSE)
                    .fetchOneInto(Integer.class);

            int nextDiagnosisId = (maxDiagnosisId != null) ? maxDiagnosisId + 1 : 1;

            diagnosisId.setText(String.valueOf(nextDiagnosisId));
            System.out.println("Next Diagnosis_ID: " + nextDiagnosisId);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load next Diagnosis_ID.");
        }
    }

    /*/**
     * Loads types into the statusTypeComboBox from the StammdatenTypDiagnose table.
     */
    private void loadDiagnosisTypes() {
        try {

            List<String> statusTypes = context
                    .select(StammdatenTypDiagnose.STAMMDATEN_TYP_DIAGNOSE.TYP_ID)
                    .from(model.db.jooq.tables.StammdatenTypDiagnose.STAMMDATEN_TYP_DIAGNOSE)
                    .fetchInto(String.class);

            ObservableList<String> observableStatusTypes = FXCollections.observableArrayList(statusTypes);
            statusTypeComboBox.setItems(observableStatusTypes);

            System.out.println("StatusTypes loaded into ComboBox.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load StatusTypes into ComboBox.");
        }
    }

    /**
     * Loads PERSONAL_IDs into the specified ComboBox from the StammdatenPersonal table.
     *
     * @param comboBox The ComboBox to populate with PERSONAL_IDs.
     */
    private void loadPersonalIDsForComboBox(ComboBox<Integer> comboBox) {
        try {

            List<Integer> personalIDs = context
                    .select(model.db.jooq.tables.StammdatenPersonal.STAMMDATEN_PERSONAL.PERSONAL_ID)
                    .from(model.db.jooq.tables.StammdatenPersonal.STAMMDATEN_PERSONAL)
                    .fetchInto(Integer.class);


            ObservableList<Integer> observablePersonalIDs = FXCollections.observableArrayList(personalIDs);
            comboBox.setItems(observablePersonalIDs);

            System.out.println("PERSONAL_IDs loaded into ComboBox.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load PERSONAL_IDs into ComboBox.");
        }
    }

    /**
     * Loads case IDs for the specified patient ID into caseIDComboBox.
     * Adds a listener to populate operation IDs based on the selected case ID.
     */
    private void loadCaseAndOpIDs() {
        try {

            caseIDComboBox.getItems().clear();
            opIDComboBox.getItems().clear();


            List<Integer> caseIDs = context.select(model.db.jooq.tables.Fall.FALL.FALL_ID)
                    .from(model.db.jooq.tables.Fall.FALL)
                    //.where(model.db.jooq.tables.Fall.FALL.PATIENTEN_ID.eq(patientId))
                    .fetchInto(Integer.class);


            caseIDComboBox.getItems().addAll(caseIDs);


            caseIDComboBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue != null) {
                    loadOpIDsForCase(newValue);
                }
            });

            System.out.println("Case IDs loaded successfully for Patient ID: " + patientId);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load Case IDs for Patient ID: " + patientId);
        }
    }

    /**
     * load the case and op ID given the patient id
     * @param patientId selected patient
     */

    private void loadPatCaseAndOpIDs(int patientId) {
        try {

            caseIDComboBox.getItems().clear();
            opIDComboBox.getItems().clear();


            List<Integer> caseIDs = context.select(model.db.jooq.tables.Fall.FALL.FALL_ID)
                    .from(model.db.jooq.tables.Fall.FALL)
                    .where(model.db.jooq.tables.Fall.FALL.PATIENTEN_ID.eq(patientId))
                    .fetchInto(Integer.class);


            caseIDComboBox.getItems().addAll(caseIDs);


            caseIDComboBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue != null) {
                    loadOpIDsForCase(newValue);
                }
            });

            System.out.println("Case IDs loaded successfully for Patient ID: " + patientId);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load Case IDs for Patient ID: " + patientId);
        }
    }
    /**
     * Loads operation IDs into opIDComboBox based on the selected case ID.
     *
     * @param caseID The selected case ID to fetch operation IDs for.
     */
    private void loadOpIDsForCase(int caseID) {
        try {

            opIDComboBox.getItems().clear();


            List<Integer> opIDs = context.select(Operation.OPERATION.OP_ID)
                    .from(Operation.OPERATION)
                    .where(Operation.OPERATION.FALL_ID.eq(caseID))
                    .fetchInto(Integer.class);


            opIDComboBox.getItems().addAll(opIDs);

            System.out.println("OP IDs loaded successfully for Case ID: " + caseID);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load OP IDs for Case ID: " + caseID);
        }
    }
    /**
     * Loads diagnosis issuer IDs into the diagnosisIssuerIdComboBox from the StammdatenPersonal table.
     */
    private void loadDiagnosisIssuerIDs() {
        try {

            diagnosisIssuerIdComboBox.getItems().clear();

            List<Integer> personalIDs = context.select(model.db.jooq.tables.StammdatenPersonal.STAMMDATEN_PERSONAL.PERSONAL_ID)
                    .from(model.db.jooq.tables.StammdatenPersonal.STAMMDATEN_PERSONAL)
                    .fetchInto(Integer.class);


            diagnosisIssuerIdComboBox.getItems().addAll(personalIDs);

            System.out.println("Diagnosis issuer IDs loaded successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load diagnosis issuer IDs.");
        }
    }

    /**
     * Loads ICD10 codes into the icd10CodeComboBox from the StammdatenIcd10Katalog table.
     */
    private void loadICD10Codes() {
        try {

            icd10CodeComboBox.getItems().clear();

            List<String> icd10Codes = context.select(model.db.jooq.tables.StammdatenIcd10Katalog.STAMMDATEN_ICD10_KATALOG.ICD10_CODE)
                    .from(model.db.jooq.tables.StammdatenIcd10Katalog.STAMMDATEN_ICD10_KATALOG)
                    .where(StammdatenIcd10Katalog.STAMMDATEN_ICD10_KATALOG.ENDSTAENDIG.eq((byte) 1))
                    .fetchInto(String.class);

            icd10CodeComboBox.getItems().addAll(icd10Codes);

            System.out.println("ICD10 codes loaded successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load ICD10 codes.");
        }
    }
    /**
     * Loads diagnosis status values into the DiagnosisStatusComboBox from the Stammdaten_Status_Diagnose table.
     */
    private void loadDiagnosisStatus() {
        try {
            List<String> statusList = context
                    .select(StammdatenStatusDiagnose.STAMMDATEN_STATUS_DIAGNOSE.STATUS_ID)
                    .from(StammdatenStatusDiagnose.STAMMDATEN_STATUS_DIAGNOSE)
                    .fetchInto(String.class);

            ObservableList<String> observableStatusList = FXCollections.observableArrayList(statusList);
            DiagnosisStatusComboBox.setItems(observableStatusList);

            System.out.println("Diagnosis statuses loaded successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load diagnosis statuses.");
        }
    }


    /**
     * save the current time of creation
     */
    private void loadErstellung() {
        creatorNameLabel.setText(Integer.toString(userID));
        creationDate.setText(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        );
        System.out.println("load loadErstellung OPController");
    }

    /**
     * load the time of change on case of editing
     */
    private void loadAenderung() {
        changeUser.setText(Integer.toString(userID));
        changeDate.setText(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        );
    }

    /**
     * Saves the diagnosis data from the GUI fields into the database.
     */
    @FXML
    void saveDiagnosis() {
        try {
            Integer selectedCaseID = caseIDComboBox.getValue();
            Integer selectedOpID = opIDComboBox.getValue();
            String selectedStatus = DiagnosisStatusComboBox.getValue();
            String creatorName = creatorNameLabel.getText();
            LocalDateTime selectedDate = diagnosisDate.getLocalDateTime();
            Integer issuerID = diagnosisIssuerIdComboBox.getValue();
            String icd10Code = icd10CodeComboBox.getValue();
            String statusType = statusTypeComboBox.getValue();

            if (selectedCaseID == null || selectedOpID == null || selectedStatus == null ||
                    creatorName == null || creatorName.trim().isEmpty() || selectedDate == null ||
                    issuerID == null || icd10Code == null || icd10Code.trim().isEmpty() ||
                    statusType == null || statusType.trim().isEmpty()) {

                showAlert("Felder mit * dürfen nicht leer sein!");
                return;
            }

            if (diagnosis_Id != null) {
                updateExistingDiagnosis(formatter);
                return;
            }

            DiagnoseRecord newDiagnosis = context.newRecord(Diagnose.DIAGNOSE);

            newDiagnosis.setFallId(selectedCaseID);
            newDiagnosis.setOpId(selectedOpID);
            newDiagnosis.setDiagnoseDatum(selectedDate);
            newDiagnosis.setIcd10Code(icd10Code);
            newDiagnosis.setFreitext(freeText.getText());
            newDiagnosis.setDiagnoseStellerId(issuerID);
            newDiagnosis.setErstellungsdatum(LocalDateTime.parse(creationDate.getText(), formatter));
            newDiagnosis.setErstellername(Integer.parseInt(creatorName));
            newDiagnosis.setAenderungsdatum(LocalDateTime.now());
            newDiagnosis.setNutzer(userID);
            newDiagnosis.setDiagnoseTyp(statusType);
            newDiagnosis.setDiagnoseStatus(selectedStatus);

            newDiagnosis.store();
            System.out.println("Diagnosis saved successfully.");

            Stage stage = (Stage) freeText.getScene().getWindow();
            stage.close();

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to save or update diagnosis.");
        }
    }

    /**
     * Displays an alert pop-up window with a custom message.
     * @param message The message to display.
     */
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Ungültige Eingabe");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Updates an existing diagnosis record based on the provided diagnosis_Id.
     */
    private void updateExistingDiagnosis(DateTimeFormatter formatter) {
        try {
            DiagnoseRecord existingDiagnosis = context.selectFrom(Diagnose.DIAGNOSE)
                    .where(Diagnose.DIAGNOSE.DIAGNOSE_ID.eq(diagnosis_Id))
                    .fetchOne();

            if (existingDiagnosis != null) {
                existingDiagnosis.setFallId(caseIDComboBox.getValue());
                existingDiagnosis.setOpId(opIDComboBox.getValue());
                existingDiagnosis.setDiagnoseDatum(diagnosisDate.getLocalDateTime());
                existingDiagnosis.setIcd10Code(icd10CodeComboBox.getValue());
                existingDiagnosis.setFreitext(freeText.getText());
                existingDiagnosis.setDiagnoseStellerId(diagnosisIssuerIdComboBox.getValue());
                existingDiagnosis.setErstellungsdatum(LocalDateTime.parse(creationDate.getText(), formatter));
                existingDiagnosis.setErstellername(Integer.parseInt(creatorNameLabel.getText()));
                existingDiagnosis.setAenderungsdatum(LocalDateTime.now());
                existingDiagnosis.setNutzer(userID);
                existingDiagnosis.setDiagnoseTyp(statusTypeComboBox.getValue());

                String selectedStatus = DiagnosisStatusComboBox.getValue();
                if (selectedStatus != null) {
                    existingDiagnosis.setDiagnoseStatus(selectedStatus);
                } else {
                    System.out.println("No status selected, keeping existing value.");
                }

                existingDiagnosis.store();
                System.out.println("Diagnosis updated successfully.");
                Stage stage = (Stage) freeText.getScene().getWindow();
                stage.close();
                diagnosisController_Overview.fetchAndPopulateTable(existingDiagnosis.getFallId());

            } else {
                System.out.println("No existing diagnosis found for editing.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to update the existing diagnosis.");
        }
    }


}
