package controller.admission;


import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import model.db.jooq.tables.Diagnose;
import model.db.jooq.tables.Operation;
import model.db.jooq.tables.StammtabelleStatustyp;
import model.db.jooq.tables.records.DiagnoseRecord;
import org.jooq.DSLContext;
import util.DateTimeSelector;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class DiagnosisController {


    @FXML
    private DateTimeSelector creationDate;


    @FXML
    private DateTimeSelector diagnosisDate;

    @FXML
    private ComboBox<Integer> diagnosisIssuerIdComboBox;


    @FXML
    private TextField freeText;

    @FXML
    private ComboBox<String> icd10CodeComboBox;

    @FXML
    private DateTimeSelector modificationDate;


    @FXML
    private ComboBox<Integer> caseIDComboBox;

    @FXML
    private ComboBox<Integer> opIDComboBox;
    @FXML
    private ComboBox<Integer> creatorNameComboBox;
    @FXML
    private ComboBox<Integer> userComboBox;
    @FXML
    private ComboBox<String> statusTypeComboBox;

    private DSLContext context;
    private Integer patientId;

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

    /**
     * Initializes the controller and loads relevant data into ComboBoxes.
     */
    @FXML
    private void initialize() {
        if (patientId != null) {
            loadCaseAndOpIDs();
            loadDiagnosisIssuerIDs();
            loadICD10Codes();
            loadPersonalIDsForComboBox(creatorNameComboBox);
            loadPersonalIDsForComboBox(userComboBox);
            loadStatusTypes();
        } else {
            System.out.println("Patient ID is null; cannot load Case and OP IDs.");
        }
    }

    /**
     * Loads status types into the statusTypeComboBox from the StammtabelleStatustyp table.
     */
    private void loadStatusTypes() {
        try {

            List<String> statusTypes = context
                    .select(StammtabelleStatustyp.STAMMTABELLE_STATUSTYP.STATUSART)
                    .from(model.db.jooq.tables.StammtabelleStatustyp.STAMMTABELLE_STATUSTYP)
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
                    .from(model.db.jooq.tables.Operation.OPERATION)
                    .where(model.db.jooq.tables.Operation.OPERATION.FALL_ID.eq(caseID))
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
                    .fetchInto(String.class);

            icd10CodeComboBox.getItems().addAll(icd10Codes);

            System.out.println("ICD10 codes loaded successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to load ICD10 codes.");
        }
    }

    /**
     * Saves the diagnosis data from the GUI fields into the database.
     */
    @FXML
    void saveDiagnosis() {
        try {
            Integer selectedCreatorName = creatorNameComboBox.getValue();
            Integer selectedUser = userComboBox.getValue();
            String selectedStatusType = String.valueOf(statusTypeComboBox.getValue().charAt(0)); // take the first letter


            if (selectedCreatorName == null || selectedUser == null ) {
                System.out.println("Required fields are missing.");
                return;
            }

            DiagnoseRecord newDiagnosis = context.newRecord(Diagnose.DIAGNOSE);

            newDiagnosis.setErstellername(selectedCreatorName);
            newDiagnosis.setNutzer(selectedUser);
            newDiagnosis.setStatustyp(selectedStatusType);

            Integer diagnosisIssuerId = diagnosisIssuerIdComboBox.getValue();
            Integer selectedCaseID = caseIDComboBox.getValue();
            Integer selectedOpID = opIDComboBox.getValue();
            LocalDateTime diagnosisDateValue = diagnosisDate.getLocalDateTime();
            String selectedICD10Code = icd10CodeComboBox.getValue();
            String freeTextValue = freeText.getText();


            newDiagnosis.setFallId(selectedCaseID);
            newDiagnosis.setOpId(selectedOpID);
            newDiagnosis.setDiagnoseDatum(diagnosisDateValue);
            newDiagnosis.setIcd10Code(selectedICD10Code);
            newDiagnosis.setFreitext(freeTextValue);
            newDiagnosis.setDiagnoseStellerId(diagnosisIssuerId);


            newDiagnosis.store();

            System.out.println("Diagnosis saved successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to save diagnosis.");
        }
    }

}
